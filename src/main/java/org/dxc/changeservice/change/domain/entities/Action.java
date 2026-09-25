package org.dxc.changeservice.change.domain.entities;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.domain.exceptions.InvalidAssignmentStateException;
import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.dxc.changeservice.change.domain.valueobjects.*;
import org.dxc.changeservice.shared.domain.exceptions.InvalidEntityStateTransitionException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Entity: Action — an implementation task linked to a Change.
 * <p>
 * Lives inside the Change aggregate; never manipulated from outside without
 * going through the Change aggregate root.
 * All domain methods are package-private by design — they are only reachable
 * via {@link Change}'s public delegation methods.
 *
 */
public final class Action {
    static final String AUTO_REJECT_TIMEOUT_REASON = "Auto-rejected: 48-hour review timeout exceeded.";

    private final UUID id;
    private final ActionKey key;
    private final Instant createdAt;

    // Mutable via domain methods only
    private Title title;
    private Description description;
    private RollbackPlan rollbackPlan;
    private ActionStatus status;
    /**
     * Full assignment history — each entry represents one team-lead assignment cycle.
     * History is never truncated; all past decisions are preserved for audit.
     */
    private final ReviewAssignmentCollection teamLeadAssignments;

    private Action(ActionKey key,
                   Title title,
                   Description description,
                   RollbackPlan rollbackPlan) {
        this.id = UUID.randomUUID();
        this.key = key;
        this.title = title;
        this.description = description;
        this.rollbackPlan = rollbackPlan;
        this.status = ActionStatus.DRAFT;
        this.createdAt = Instant.now();
        this.teamLeadAssignments = ReviewAssignmentCollection.empty();
    }

    /**
     * Reconstitution constructor — for infrastructure use only.
     */
    private Action(UUID id,
                   ActionKey key,
                   Title title,
                   Description description,
                   RollbackPlan rollbackPlan,
                   ActionStatus status,
                   ReviewAssignmentCollection assignments,
                   Instant createdAt) {
        this.id = id;
        this.key = key;
        this.title = title;
        this.description = description;
        this.rollbackPlan = rollbackPlan;
        this.status = status;
        this.teamLeadAssignments = assignments;
        this.createdAt = createdAt;
    }

    /**
     * Starts the step builder for creating an action with all required fields.
     *
     * @return first builder step
     */
    public static KeyStep createActionStepBuilder() {
        return new Steps();
    }

    /**
     * Reconstitutes the complete persisted Action state without raising events.
     * This single factory mirrors every persisted domain field.
     */
    public static Action reconstitute(UUID id,
                                      ActionKey key,
                                      Title title,
                                      Description description,
                                      RollbackPlan rollbackPlan,
                                      ActionStatus status,
                                      ReviewAssignmentCollection assignments,
                                      Instant createdAt) {
        return new Action(id, key, title, description, rollbackPlan, status,
                assignments, createdAt);
    }

    /**
     * Legacy reconstitution overload for test fixtures without an explicit ActionKey.
     */
    public static Action reconstitute(UUID id,
                                      Title title,
                                      Description description,
                                      RollbackPlan rollbackPlan,
                                      ActionStatus status,
                                      ReviewAssignmentCollection assignments,
                                      Instant createdAt) {
        return reconstitute(id, null, title, description, rollbackPlan, status,
                assignments, createdAt);
    }

    // -------------------------------------------------------------------------

    /**
     * Assigns one or more team leads to review and implement this Action.
     * Additional reviewers may be assigned throughout team review, including
     * after earlier approvals, until the Change is submitted.
     */
    List<ReviewAssignment> assignTeamLeads(TeamLeadId... teamLeadIds) {
        requireOneOf("assign team leads to action",
                ActionStatus.DRAFT,
                ActionStatus.PENDING_ASSIGNMENT,
                ActionStatus.IN_REVIEW,
                ActionStatus.READY_FOR_EXECUTION);
        List<ReviewAssignment> created = Arrays.stream(teamLeadIds)
                .map(ReviewAssignment::create)
                .toList();
        created.forEach(teamLeadAssignments::add);
        this.status = ActionStatus.IN_REVIEW;
        return created;
    }

    /**
     * Unassigns one or more pending team leads from this Action (rollback).
     * Only permitted while the Action is IN_REVIEW.
     * Recalculates status:
     * - If no active assignments remain -> PENDING_ASSIGNMENT
     * - If remaining active assignments are all approved -> READY_FOR_EXECUTION
     * - Otherwise -> remains IN_REVIEW
     */
    List<ReviewAssignment> unassignTeamLeads(TeamLeadId... teamLeadIds) {
        requireOneOf("unassign team leads from action", ActionStatus.IN_REVIEW);
        List<ReviewAssignment> removed = teamLeadAssignments.removePendingAssignments(teamLeadIds);
        recalculateStatusAfterUnassignment();
        return removed;
    }

    private void recalculateStatusAfterUnassignment() {
        if (teamLeadAssignments.activeAssignments().isEmpty())
            this.status = ActionStatus.PENDING_ASSIGNMENT;
        else
            recalculateReviewStatus();
    }

    /**
     * Replaces one or more rejected assignments while retaining an explicit audit link to each.
     */
    List<ReviewAssignment> replaceRejectedTeamLeads(TeamLeadReplacement... replacements) {
        requireOneOf("replace rejected team leads on action",
                ActionStatus.PENDING_ASSIGNMENT, ActionStatus.IN_REVIEW);

        List<ReviewAssignment> added = Arrays.stream(replacements)
                .map(replacement -> {
                    ReviewAssignment rejectedAssignment = teamLeadAssignments.findById(replacement.previousAssignmentId())
                            .orElseThrow(() -> new InvalidAssignmentStateException(
                                    "Previous assignment [" + replacement.previousAssignmentId()
                                            + "] does not belong to this Action."));
                    if (rejectedAssignment.getDecisionStatus() != ReviewDecision.REJECTED)
                        throw new InvalidAssignmentStateException(
                                "Review assignment [" + replacement.previousAssignmentId()
                                        + "] cannot be replaced because it was not rejected.");
                    if (rejectedAssignment.getTeamLeadId().equals(replacement.replacementTeamLeadId()))
                        throw new InvalidAssignmentStateException(
                                "Rejected assignment [" + replacement.previousAssignmentId()
                                        + "] must be replaced by a different Team Lead.");

                    return ReviewAssignment.createReplacement(
                            replacement.replacementTeamLeadId(), replacement.previousAssignmentId());
                })
                .toList();
        added.forEach(teamLeadAssignments::add);
        recalculateReviewStatus();
        return added;
    }

    /**
     * Records the assigned team lead's review decision.
     * Recalculates the Action from all current reviewer slots. The Action becomes
     * READY_FOR_EXECUTION only when every active reviewer approved.
     */
    ReviewAssignment recordTeamLeadDecision(TeamLeadId teamLeadId,
                                            ReviewDecision decision,
                                            String justification) {
        requireOneOf("record team lead decision on assignment", ActionStatus.IN_REVIEW);
        ReviewAssignment assignment = teamLeadAssignments
                .findPendingByTeamLeadId(teamLeadId)
                .orElseThrow(() -> new InvalidAssignmentStateException(
                        "No pending assignment found for team lead id =" + teamLeadId));

        assignment.recordDecision(decision, justification);
        teamLeadAssignments.clearPending(teamLeadId);
        recalculateReviewStatus();
        return assignment;
    }

    /**
     * Auto-rejects the pending assignment after the 48-hour SLA timeout.
     * Keeps the Action in review while the rejected reviewer slot awaits replacement.
     */
    void autoRejectTimeoutAssignment(TeamLeadId teamLeadId) {
        requireOneOf("auto reject timeout assignment", ActionStatus.IN_REVIEW);
        ReviewAssignment assignment = teamLeadAssignments
                .findPendingByTeamLeadId(teamLeadId)
                .orElseThrow(() -> new InvalidAssignmentStateException(
                        "No pending assignment found for team lead id =" + teamLeadId));

        assignment.recordDecision(ReviewDecision.REJECTED, AUTO_REJECT_TIMEOUT_REASON);
        teamLeadAssignments.clearPending(teamLeadId);
        recalculateReviewStatus();
    }

    /**
     * Transitions the Action from READY_FOR_EXECUTION to IN_PROGRESS.
     * Called by the Change aggregate when the execution phase officially starts.
     * Package-private — only reachable through Change.startExecution().
     */
    void releaseForExecution() {
        requireOneOf("release action for execution", ActionStatus.READY_FOR_EXECUTION);
        this.status = ActionStatus.IN_PROGRESS;
    }

    /**
     * Marks this Action as fully completed.
     * Only allowed when the Action is IN_PROGRESS.
     * Called by the Change aggregate through Change.markActionAsDone().
     */
    void markAsDone(TeamLeadId requestingTeamLeadId) {
        requireOneOf("mark action as done", ActionStatus.IN_PROGRESS);
        boolean isAuthorizedExecutor = teamLeadAssignments
                .hasActiveApprovalFor(requestingTeamLeadId);

        if (!isAuthorizedExecutor)
            throw new InvalidEntityStateTransitionException(
                    "Cannot mark Action as done: Team Lead [" + requestingTeamLeadId.value() +
                            "] is not the authorized executing owner (no APPROVED assignment found)."
            );
        this.status = ActionStatus.DONE;
    }

    /**
     * Cancels this Action.
     * Called by the Change aggregate when the parent Change is cancelled or
     * outright rejected by the Outsourcing Manager.
     * Terminal — no recovery from CANCELLED.
     */
    void cancel() {
        this.status = ActionStatus.CANCELLED;
    }

    List<TeamLeadId> updateContent(Title newTitle,
                                   Description newDescription,
                                   RollbackPlan newRollbackPlan,
                                   boolean approvedActionEditAllowed) {
        if (newTitle == null && newDescription == null && newRollbackPlan == null) {
            return List.of();
        }
        requireEditable(approvedActionEditAllowed);
        boolean reopenReview = this.status == ActionStatus.READY_FOR_EXECUTION
                || teamLeadAssignments.hasActiveReworkRequest();
        if (newTitle != null) this.title = newTitle;
        if (newDescription != null) this.description = newDescription;
        if (newRollbackPlan != null) this.rollbackPlan = newRollbackPlan;
        if (!reopenReview) return List.of();

        List<ReviewAssignment> assignmentsToReopen = teamLeadAssignments.activeAssignments().stream()
                .filter(assignment -> assignment.getDecisionStatus() != ReviewDecision.REJECTED)
                .toList();
        return reopenAssignments(assignmentsToReopen);
    }



    // -------------------------------------------------------------------------
    // Getters
    // -------------------------------------------------------------------------

    /**
     * Returns the action identifier.
     *
     * @return action identifier
     */
    public UUID getId() {
        return id;
    }

    /**
     * Returns the human-readable action business key (e.g. CHG-YYYYMM-NNNN-ACT-01).
     *
     * @return action key, or {@code null} if unattached to a change
     */
    public ActionKey getKey() {
        return key;
    }

    /**
     * Returns the action title.
     *
     * @return action title
     */
    public Title getTitle() {
        return title;
    }

    /**
     * Returns the action description.
     *
     * @return action description
     */
    public Description getDescription() {
        return description;
    }

    /**
     * Returns the rollback plan.
     *
     * @return rollback plan
     */
    public RollbackPlan getRollbackPlan() {
        return rollbackPlan;
    }

    /**
     * Returns the current action status.
     *
     * @return action status
     */
    public ActionStatus getStatus() {
        return status;
    }

    /** Returns the number of current assignments still awaiting a decision. */
    public long getPendingReviewCount() {
        return teamLeadAssignments.pendingActiveCount();
    }

    /** Returns the number of current assignments with an approval. */
    public long getApprovedCount() {
        return teamLeadAssignments.approvedActiveCount();
    }

    /** Returns the number of current assignments requesting content changes. */
    public long getReworkRequestedCount() {
        return teamLeadAssignments.reworkRequestedActiveCount();
    }

    /** Returns the number of rejected reviewer slots that need a replacement. */
    public long getReplacementRequiredCount() {
        return teamLeadAssignments.replacementRequiredCount();
    }

    /** Returns whether the assignment is a current leaf in the replacement history. */
    public boolean isAssignmentActive(UUID assignmentId) {
        return teamLeadAssignments.isActive(assignmentId);
    }

    /**
     * Returns when the action was created.
     *
     * @return creation timestamp
     */
    public Instant getCreatedAt() {
        return createdAt;
    }

    /**
     * Returns an immutable view of the Team Lead assignment history.
     *
     * @return assignment history
     */
    public List<ReviewAssignment> getTeamLeadAssignments() {
        return teamLeadAssignments.toUnmodifiableList();
    }

    /** Returns Team Leads whose current leaf assignment is pending. */
    List<TeamLeadId> getPendingActiveTeamLeadIds() {
        return teamLeadAssignments.activeAssignments().stream()
                .filter(ReviewAssignment::isPending)
                .map(ReviewAssignment::getTeamLeadId)
                .toList();
    }

    /** Returns the Team Leads on the current assignment leaves. */
    List<TeamLeadId> getActiveTeamLeadIds() {
        return teamLeadAssignments.activeAssignments().stream()
                .map(ReviewAssignment::getTeamLeadId)
                .distinct()
                .toList();
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    /**
     * Applies a team lead's review decision to the Action's lifecycle status.
     * All current approvals → READY_FOR_EXECUTION; every other combination → IN_REVIEW.
     */
    private void recalculateReviewStatus() {
        this.status = teamLeadAssignments.allActiveAssignmentsApproved()
                ? ActionStatus.READY_FOR_EXECUTION
                : ActionStatus.IN_REVIEW;
    }

    /**
     * Guards that Action content may only be edited before review or while a
     * current reviewer explicitly requests rework.
     */
    private void requireEditable(boolean approvedActionEditAllowed) {
        boolean editableForRework = this.status == ActionStatus.IN_REVIEW
                && teamLeadAssignments.hasActiveReworkRequest();
        boolean editableAfterApproval = approvedActionEditAllowed
                && this.status == ActionStatus.READY_FOR_EXECUTION;
        if (this.status != ActionStatus.DRAFT
                && this.status != ActionStatus.PENDING_ASSIGNMENT
                && !editableForRework
                && !editableAfterApproval)
            throw new InvalidEntityStateTransitionException(
                    "Action content can only be edited in DRAFT, PENDING_ASSIGNMENT, "
                            + "IN_REVIEW with an active rework request, or during an "
                            + "TEAM_REVIEW after approval. Current: "
                            + this.status);
    }

    private void reopenAssignment(ReviewAssignment assignment) {
        teamLeadAssignments.add(ReviewAssignment.createReplacement(
                assignment.getTeamLeadId(),
                PreviousAssignmentId.of(assignment.getId())));
    }

    private List<TeamLeadId> reopenAssignments(List<ReviewAssignment> assignmentsToReopen) {
        assignmentsToReopen.forEach(this::reopenAssignment);
        recalculateReviewStatus();
        return assignmentsToReopen.stream()
                .map(ReviewAssignment::getTeamLeadId)
                .toList();
    }

    private void requireOneOf(String operation, ActionStatus... allowed) {
        if (Arrays.stream(allowed).anyMatch(actionStatus -> this.status == actionStatus))
            return;
        throw new InvalidEntityStateTransitionException(
                "Operation '" + operation + "' is not permitted when status is [" + this.status + "]. "
                        + "Allowed: " + Arrays.toString(allowed));
    }

    // =========================================================================
    // Step Builder — compile-time enforcement of all mandatory fields
    // =========================================================================

    /**
     * Builder step that captures the action business key.
     */
    public interface KeyStep extends TitleStep {
        /**
         * Sets the action key.
         *
         * @param key action key
         * @return next builder step
         */
        TitleStep key(ActionKey key);
    }

    /**
     * Builder step that captures the action title.
     */
    public interface TitleStep {
        /**
         * Sets the mandatory action title.
         *
         * @param title action title
         * @return next builder step
         */
        DescriptionStep title(Title title);
    }

    /**
     * Builder step that captures the action description.
     */
    public interface DescriptionStep {
        /**
         * Sets the mandatory action description.
         *
         * @param description action description
         * @return next builder step
         */
        RollbackPlanStep description(Description description);
    }

    /**
     * Builder step that captures the rollback plan.
     */
    public interface RollbackPlanStep {
        /**
         * Sets the rollback plan for the action.
         *
         * @param rollbackPlan rollback plan
         * @return terminal builder step
         */
        TerminalStep rollbackPlan(RollbackPlan rollbackPlan);
    }

    /**
     * Final builder step that creates the action.
     */
    public interface TerminalStep {
        /**
         * Creates the action after all mandatory fields have been provided.
         *
         * @return new action
         */
        Action build();
    }

    /**
     * Step-builder implementation for creating an action.
     */
    public static final class Steps
            implements KeyStep, TitleStep, DescriptionStep, RollbackPlanStep, TerminalStep {

        private Steps() {
        }

        private ActionKey key;
        private Title title;
        private Description description;
        private RollbackPlan rollbackPlan;

        @Override
        public TitleStep key(ActionKey key) {
            this.key = Objects.requireNonNull(key, DomainConstraints.ACTION_KEY_NOT_NULL_MESSAGE);
            return this;
        }

        @Override
        public DescriptionStep title(Title title) {
            this.title = title;
            return this;
        }

        @Override
        public RollbackPlanStep description(Description description) {
            this.description = description;
            return this;
        }

        @Override
        public TerminalStep rollbackPlan(RollbackPlan rollbackPlan) {
            this.rollbackPlan = rollbackPlan;
            return this;
        }

        @Override
        public Action build() {
            return new Action(key, title, description, rollbackPlan);
        }
    }
}
