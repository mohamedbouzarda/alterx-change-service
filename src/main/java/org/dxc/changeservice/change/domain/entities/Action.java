package org.dxc.changeservice.change.domain.entities;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.domain.exceptions.InvalidAssignmentStateException;
import org.dxc.changeservice.change.domain.valueobjects.*;
import org.dxc.changeservice.seedwork.domain.exceptions.InvalidEntityStateTransitionException;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Entity: Action — an implementation task linked to a Change.
 * <p>
 * Lives inside the Change aggregate; never manipulated from outside without
 * going through the Change aggregate root.
 * All domain methods are package-private by design — they are only reachable
 * via {@link Change}'s public delegation methods.
 *
 * @author SAADEN Yassin
 */
public final class Action {
    static final String AUTO_REJECT_TIMEOUT_REASON = "Auto-rejected: 48-hour review timeout exceeded.";

    private final UUID id;
    private final Instant createdAt;

    // Mutable via domain methods only
    private Title title;
    private Description description;
    private RollbackPlan rollbackPlan;
    private ActionStatus status;
    private boolean unsubmittedChanges;

    /**
     * Full assignment history — each entry represents one team-lead assignment cycle.
     * History is never truncated; all past decisions are preserved for audit.
     */
    private final ReviewAssignmentCollection teamLeadAssignments;

    private Action(Title title,
                   Description description,
                   RollbackPlan rollbackPlan) {
        this.id = UUID.randomUUID();
        this.title = title;
        this.description = description;
        this.rollbackPlan = rollbackPlan;
        this.status = ActionStatus.DRAFT;
        this.unsubmittedChanges = false;
        this.createdAt = Instant.now();
        this.teamLeadAssignments = ReviewAssignmentCollection.empty();
    }

    /**
     * Reconstitution constructor — for infrastructure use only.
     */
    private Action(UUID id,
                   Title title,
                   Description description,
                   RollbackPlan rollbackPlan,
                   ActionStatus status,
                   boolean unsubmittedChanges,
                   ReviewAssignmentCollection assignments,
                   Instant createdAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.rollbackPlan = rollbackPlan;
        this.status = status;
        this.unsubmittedChanges = unsubmittedChanges;
        this.teamLeadAssignments = assignments;
        this.createdAt = createdAt;
    }

    /**
     * Starts the step builder for creating an action with all required fields.
     *
     * @return first builder step
     */
    public static TitleStep createActionStepBuilder() {
        return new Steps();
    }

    /**
     * Reconstitutes the complete persisted Action state without raising events.
     * This single factory mirrors every persisted domain field.
     */
    public static Action reconstitute(UUID id,
                                      Title title,
                                      Description description,
                                      RollbackPlan rollbackPlan,
                                      ActionStatus status,
                                      boolean unsubmittedChanges,
                                      ReviewAssignmentCollection assignments,
                                      Instant createdAt) {
        return new Action(id, title, description, rollbackPlan, status,
                unsubmittedChanges, assignments, createdAt);
    }

    // -------------------------------------------------------------------------

    /**
     * Assigns a team lead to review and implement this Action.
     * Additional reviewers may be assigned throughout team review, including
     * after earlier approvals, until the Change is submitted.
     */
    ReviewAssignment assignTeamLead(TeamLeadId teamLeadId) {
        requireOneOf("assign team lead to action",
                ActionStatus.DRAFT,
                ActionStatus.PENDING_ASSIGNMENT,
                ActionStatus.IN_REVIEW,
                ActionStatus.READY_FOR_EXECUTION);
        ReviewAssignment assignment = ReviewAssignment.create(teamLeadId);
        teamLeadAssignments.add(assignment);
        this.status = ActionStatus.IN_REVIEW;
        return assignment;
    }

    /**
     * Replaces a rejected assignment while retaining an explicit audit link to it.
     */
    ReviewAssignment replaceRejectedTeamLead(PreviousAssignmentId previousAssignmentId,
                                             TeamLeadId replacementTeamLeadId) {
        requireOneOf("replace rejected team lead on action",
                ActionStatus.PENDING_ASSIGNMENT, ActionStatus.IN_REVIEW);
        ReviewAssignment rejectedAssignment = teamLeadAssignments.findById(previousAssignmentId)
                .orElseThrow(() -> new InvalidAssignmentStateException(
                        "Previous assignment [" + previousAssignmentId
                                + "] does not belong to this Action."));
        if (rejectedAssignment.getDecisionStatus() != ReviewDecision.REJECTED)
            throw new InvalidAssignmentStateException(
                    "Review assignment [" + previousAssignmentId
                            + "] cannot be replaced because it was not rejected.");
        if (rejectedAssignment.getTeamLeadId().equals(replacementTeamLeadId))
            throw new InvalidAssignmentStateException(
                    "Rejected assignment [" + previousAssignmentId
                            + "] must be replaced by a different Team Lead.");
        ReviewAssignment replacement = ReviewAssignment.createReplacement(
                replacementTeamLeadId, previousAssignmentId);
        teamLeadAssignments.add(replacement);
        recalculateReviewStatus();
        return replacement;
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

    void resetToDraft() {
        this.status = ActionStatus.DRAFT;
        this.unsubmittedChanges = false;
    }

    /**
     * Resets this Action to PENDING_ASSIGNMENT after an Outsourcing Manager rework request.
     * Only valid from READY_FOR_EXECUTION — the only possible state when the
     * Change is in OUTSOURCING_REVIEW, which is the only state where a rework signal can arrive.
     */
    void resetForRework() {
        requireOneOf("reset action for rework", ActionStatus.READY_FOR_EXECUTION);
        this.status = ActionStatus.PENDING_ASSIGNMENT;
    }

    void updateTitle(Title newTitle) {
        requireEditable();
        this.title = newTitle;
        markUnsubmittedChanges();
    }

    void updateDescription(Description description) {
        requireEditable();
        this.description = description;
        markUnsubmittedChanges();
    }

    void updateRollbackPlan(RollbackPlan rollbackPlan) {
        requireEditable();
        this.rollbackPlan = rollbackPlan;
        markUnsubmittedChanges();
    }

    /**
     * Opens a fresh review attempt for every non-rejected active reviewer after
     * the Change Lead has modified the Action.
     */
    void submitAfterRework() {
        requireOneOf("resubmit action after rework", ActionStatus.IN_REVIEW);
        if (!teamLeadAssignments.hasActiveReworkRequest())
            throw new InvalidAssignmentStateException(
                    "Action cannot be resubmitted because no active assignment requested rework.");
        if (!unsubmittedChanges)
            throw new InvalidAssignmentStateException(
                    "Action cannot be resubmitted until its content is modified.");

        List<ReviewAssignment> assignmentsToReopen = teamLeadAssignments.activeAssignments().stream()
                .filter(assignment -> assignment.getDecisionStatus() != ReviewDecision.REJECTED)
                .toList();
        unsubmittedChanges = false;
        assignmentsToReopen.forEach(this::reopenAssignment);
        recalculateReviewStatus();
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

    /** Returns whether requested edits exist but have not been submitted for review. */
    public boolean hasUnsubmittedChanges() {
        return unsubmittedChanges;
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
    private void requireEditable() {
        boolean editableForRework = this.status == ActionStatus.IN_REVIEW
                && teamLeadAssignments.hasActiveReworkRequest();
        if (this.status != ActionStatus.DRAFT
                && this.status != ActionStatus.PENDING_ASSIGNMENT
                && !editableForRework)
            throw new InvalidEntityStateTransitionException(
                    "Action content can only be edited in DRAFT, PENDING_ASSIGNMENT, "
                            + "or IN_REVIEW with an active rework request. Current: "
                            + this.status);
    }

    private void markUnsubmittedChanges() {
        if (teamLeadAssignments.hasActiveReworkRequest())
            unsubmittedChanges = true;
    }

    private void reopenAssignment(ReviewAssignment assignment) {
        teamLeadAssignments.add(ReviewAssignment.createReplacement(
                assignment.getTeamLeadId(),
                PreviousAssignmentId.of(assignment.getId())));
    }

    private void requireOneOf(String operation, ActionStatus... allowed) {
        for (ActionStatus actionStatus : allowed) {
            if (this.status == actionStatus) return;
        }
        throw new InvalidEntityStateTransitionException(
                "Operation '" + operation + "' is not permitted when status is [" + this.status + "]. "
                        + "Allowed: " + Arrays.toString(allowed));
    }

    // =========================================================================
    // Step Builder — compile-time enforcement of all mandatory fields
    // =========================================================================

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
            implements TitleStep, DescriptionStep, RollbackPlanStep, TerminalStep {

        private Steps() {
        }

        private Title title;
        private Description description;
        private RollbackPlan rollbackPlan;
        /**
         * Sets the title.
         *
         * @param title title
         * @return result
         */
        @Override
        public DescriptionStep title(Title title) {
            this.title = title;
            return this;
        }
        /**
         * Sets the description.
         *
         * @param description description
         * @return result
         */

        @Override
        public RollbackPlanStep description(Description description) {
            this.description = description;
            return this;
        }
        /**
         * Sets the rollback plan.
         *
         * @param rollbackPlan rollback plan
         * @return result
         */

        @Override
        public TerminalStep rollbackPlan(RollbackPlan rollbackPlan) {
            this.rollbackPlan = rollbackPlan;
            return this;
        }
        /**
         * Builds the aggregate instance.
         *
         * @return result
         */

        @Override
        public Action build() {
            return new Action(title, description, rollbackPlan);
        }
    }
}
