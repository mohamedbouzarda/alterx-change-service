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

    private final UUID id;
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

    private Action(Title title,
                   Description description,
                   RollbackPlan rollbackPlan) {
        this.id = UUID.randomUUID();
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
                   Title title,
                   Description description,
                   RollbackPlan rollbackPlan,
                   ActionStatus status,
                   ReviewAssignmentCollection assignments,
                   Instant createdAt) {
        this.id = id;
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
    public static TitleStep createActionStepBuilder() {
        return new Steps();
    }

    /**
     * Reconstitutes an action from persistence without raising domain events.
     *
     * @param id persisted action identifier
     * @param title action title
     * @param description action description
     * @param rollbackPlan rollback instructions
     * @param status persisted action status
     * @param assignments assignment history
     * @param createdAt creation timestamp
     * @return reconstituted action
     */
    public static Action reconstitute(UUID id,
                                      Title title,
                                      Description description,
                                      RollbackPlan rollbackPlan,
                                      ActionStatus status,
                                      ReviewAssignmentCollection assignments,
                                      Instant createdAt) {
        return new Action(id, title, description, rollbackPlan, status, assignments, createdAt);
    }

    // -------------------------------------------------------------------------
    // Domain methods — all package-private; called only through Change
    // -------------------------------------------------------------------------

    /**
     * Assigns a team lead to review and implement this Action.
     * Only allowed when the Action is in DRAFT or PENDING_ASSIGNMENT status.
     */
    void assignTeamLead(TeamLeadId teamLeadId) {
        requireOneOf("assign team lead to action", ActionStatus.DRAFT, ActionStatus.PENDING_ASSIGNMENT);
        teamLeadAssignments.add(ReviewAssignment.create(teamLeadId));
        this.status = ActionStatus.IN_REVIEW;
    }

    /**
     * Records the assigned team lead's review decision.
     * Transitions to READY_FOR_EXECUTION (APPROVED) or back to PENDING_ASSIGNMENT
     * (REJECTED or REQUEST_REWORK), allowing a new assignment cycle.
     */
    void recordTeamLeadDecision(TeamLeadId teamLeadId, ReviewDecision decision, String justification) {
        requireOneOf("record team lead decision on assignment", ActionStatus.IN_REVIEW);
        ReviewAssignment assignment = teamLeadAssignments
                .findPendingByTeamLeadId(teamLeadId)
                .orElseThrow(() -> new InvalidAssignmentStateException(
                        "No pending assignment found for team lead id =" + teamLeadId));

        assignment.recordDecision(decision, justification);
        teamLeadAssignments.clearPending(teamLeadId);
        applyDecisionToStatus(decision);
    }

    /**
     * Auto-rejects the pending assignment after the 48-hour SLA timeout.
     * Returns the Action to PENDING_ASSIGNMENT for re-assignment.
     */
    void autoRejectTimeoutAssignment(TeamLeadId teamLeadId) {
        requireOneOf("auto reject timeout assignment", ActionStatus.IN_REVIEW);
        ReviewAssignment assignment = teamLeadAssignments
                .findPendingByTeamLeadId(teamLeadId)
                .orElseThrow(() -> new InvalidAssignmentStateException(
                        "No pending assignment found for team lead id =" + teamLeadId));

        assignment.recordDecision(ReviewDecision.REJECTED,
                "Auto-rejected: 48-hour review timeout exceeded.");
        teamLeadAssignments.clearPending(teamLeadId);
        applyDecisionToStatus(ReviewDecision.REJECTED);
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
        boolean isAuthorizedExecutor = teamLeadAssignments.toUnmodifiableList().stream()
                .anyMatch(assignment ->
                        assignment.getTeamLeadId().equals(requestingTeamLeadId) &&
                                assignment.getDecisionStatus() == ReviewDecision.APPROVED);

        if (!isAuthorizedExecutor) {
            throw new InvalidEntityStateTransitionException(
                    "Cannot mark Action as done: Team Lead [" + requestingTeamLeadId.value() +
                            "] is not the authorized executing owner (no APPROVED assignment found)."
            );
        }
        this.status = ActionStatus.DONE;
    }

    /**
     * Cancels this Action.
     * Called by the Change aggregate when the parent Change is cancelled or
     * outright rejected by the Supplier Manager.
     * Terminal — no recovery from CANCELLED.
     */
    void cancel() {
        this.status = ActionStatus.CANCELLED;
    }

    void resetToDraft() {
        this.status = ActionStatus.DRAFT;
    }

    /**
     * Resets this Action to PENDING_ASSIGNMENT after a Supplier Manager rework request.
     * Only valid from READY_FOR_EXECUTION — the only possible state when the
     * Change is in SUPPLIER_REVIEW, which is the only state where a rework signal can arrive.
     */
    void resetForRework() {
        requireOneOf("reset action for rework", ActionStatus.READY_FOR_EXECUTION);
        this.status = ActionStatus.PENDING_ASSIGNMENT;
    }

    void updateTitle(Title newTitle) {
        requireEditable();
        this.title = newTitle;
    }

    void updateDescription(Description description) {
        requireEditable();
        this.description = description;
    }

    void updateRollbackPlan(RollbackPlan rollbackPlan) {
        requireEditable();
        this.rollbackPlan = rollbackPlan;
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

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    /**
     * Applies a team lead's review decision to the Action's lifecycle status.
     * APPROVED        → READY_FOR_EXECUTION
     * REJECTED        → PENDING_ASSIGNMENT (needs a new team lead)
     * REQUEST_REWORK  → PENDING_ASSIGNMENT (needs a new team lead after content edits)
     */
    private void applyDecisionToStatus(ReviewDecision decision) {
        switch (decision) {
            case APPROVED -> this.status = ActionStatus.READY_FOR_EXECUTION;
            case REJECTED,
                 REQUEST_REWORK -> this.status = ActionStatus.PENDING_ASSIGNMENT;
        }
    }

    /**
     * Guards that Action content (title, description, rollback plan) may only be
     * edited while the Action has not yet entered the review pipeline or is
     * awaiting a new assignment after rework/rejection.
     */
    private void requireEditable() {
        if (this.status != ActionStatus.DRAFT && this.status != ActionStatus.PENDING_ASSIGNMENT) {
            throw new InvalidEntityStateTransitionException(
                    "Action content can only be edited in DRAFT or PENDING_ASSIGNMENT status. Current: "
                            + this.status);
        }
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
         * @param title title value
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
         * @param description description value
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
         * @param rollbackPlan rollback plan value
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
