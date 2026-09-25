package org.dxc.changeservice.change.domain.entities;

import org.dxc.changeservice.change.domain.enums.*;
import org.dxc.changeservice.change.domain.events.*;
import org.dxc.changeservice.change.domain.valueobjects.*;
import org.dxc.changeservice.shared.domain.entities.AbstractAggregateRoot;
import org.dxc.changeservice.shared.domain.exceptions.EntityNotFoundException;
import org.dxc.changeservice.shared.domain.exceptions.InvalidEntityStateTransitionException;

import java.time.Instant;
import java.util.*;

/**
 * Aggregate Root for the Change bounded context.
 * <p>
 * Invariants enforced here:
 * <ul>
 *   <li>ChangeKey is immutable once set.</li>
 *   <li>Status transitions follow the defined FSM — enforced via {@code requireOneOf} guards.</li>
 *   <li>RiskAssessment is always derived from Probability × ImpactLevel; never set directly.</li>
 *   <li>Actions and Attachments are managed only through this root — their package-private
 *       mutation methods are unreachable from outside the {@code entities} package.</li>
 *   <li>Domain events are accumulated internally and pulled atomically via {@link #pullDomainEvents()}.</li>
 * </ul>
 *
 */
public final class Change extends AbstractAggregateRoot<UUID> {

    // -------------------------------------------------------------------------
    // Identity — immutable
    // -------------------------------------------------------------------------
    private final ChangeKey key;
    private final ChangeLeadId changeLeadId;
    private final CampusId ownerCampusId;
    private final Instant createdAt;

    // -------------------------------------------------------------------------
    // Mutable state — domain-method access only, no public setters
    // -------------------------------------------------------------------------
    private Title title;
    private Description description;
    private CampusId clientCampusId;
    private ChangeStatus status;
    private Probability probability;
    private ImpactLevel impactLevel;
    private RiskAssessment riskAssessment;

    // -------------------------------------------------------------------------
    // First-class collections
    // -------------------------------------------------------------------------
    private final ActionCollection actions;
    private final AttachmentCollection attachments;

    // =========================================================================
    // Construction
    // =========================================================================

    private Change(ChangeKey key,
                   Title title,
                   Description description,
                   CampusId clientCampusId,
                   CampusId ownerCampusId,
                   Probability probability,
                   ImpactLevel impactLevel,
                   ChangeLeadId changeLeadId) {
        super(UUID.randomUUID());
        this.key = key;
        this.title = title;
        this.description = description;
        this.clientCampusId = clientCampusId;
        this.ownerCampusId = ownerCampusId;
        this.probability = probability;
        this.impactLevel = impactLevel;
        this.riskAssessment = RiskAssessment.of(probability, impactLevel);
        this.changeLeadId = changeLeadId;
        this.status = ChangeStatus.DRAFT;
        this.createdAt = Instant.now();
        this.actions = ActionCollection.empty();
        this.attachments = AttachmentCollection.empty();

        raiseDomainEvents(
                new ChangeCreatedEvent(
                        this.id,
                        this.key,
                        this.title,
                        this.changeLeadId,
                        this.riskAssessment.level(),
                        this.riskAssessment.score(),
                        this.probability,
                        this.impactLevel,
                        this.createdAt)
        );
    }

    /**
     * Reconstitution constructor — used by the infrastructure mapper only.
     * No events are fired during reconstitution.
     */
    private Change(UUID id,
                   ChangeKey key,
                   Title title,
                   Description description,
                   CampusId clientCampusId,
                   CampusId ownerCampusId,
                   ChangeStatus status,
                   Probability probability,
                   ImpactLevel impactLevel,
                   RiskAssessment riskAssessment,
                   ChangeLeadId changeLeadId,
                   Instant createdAt,
                   ActionCollection actions,
                   AttachmentCollection attachments) {
        super(id);
        this.key = key;
        this.title = title;
        this.description = description;
        this.clientCampusId = clientCampusId;
        this.ownerCampusId = ownerCampusId;
        this.status = status;
        this.probability = probability;
        this.impactLevel = impactLevel;
        this.riskAssessment = riskAssessment;
        this.changeLeadId = changeLeadId;
        this.createdAt = createdAt;
        this.actions = actions;
        this.attachments = attachments;
    }

    /**
     * Entry point for creating a new Change.
     * Step Builder — compile-time enforcement of all mandatory fields.
     *
     * @return first builder step
     */
    public static KeyStep createChangeStepBuilder() {
        return new CreateChangeSteps();
    }

    /**
     * Entry point for reconstituting a Change from persistence.
     * Called exclusively by the infrastructure mapper — never by domain or application code.
     *
     * @param id           persisted change identifier
     * @param key          persisted business key
     * @param title        persisted title
     * @param description  persisted description
     * @param status       persisted lifecycle status
     * @param probability  persisted probability input
     * @param impactLevel  persisted impact input
     * @param changeLeadId owning Change Lead identifier
     * @param createdAt    creation timestamp
     * @param actions      persisted action collection
     * @param attachments  persisted attachment collection
     * @return reconstituted change aggregate
     */
    public static Change reconstitute(UUID id,
                                      ChangeKey key,
                                      Title title,
                                      Description description,
                                      CampusId clientCampusId,
                                      CampusId ownerCampusId,
                                      ChangeStatus status,
                                      Probability probability,
                                      ImpactLevel impactLevel,
                                      ChangeLeadId changeLeadId,
                                      Instant createdAt,
                                      ActionCollection actions,
                                      AttachmentCollection attachments) {
        return new Change(id, key, title, description, clientCampusId, ownerCampusId,
                status, probability, impactLevel,
                RiskAssessment.of(probability, impactLevel), changeLeadId,
                createdAt, actions, attachments);
    }

    // =========================================================================
    // Change lifecycle — state-transition domain methods
    // =========================================================================

    /**
     * Cancels this Change before it is submitted externally. Permitted from
     * DRAFT and TEAM_REVIEW.
     * <p>
     * A Change submitted to the Outsourcing Manager cannot be cancelled by the
     * Change Lead, preserving the audit trail for an external review.
     * All Actions are cascade-cancelled regardless of their current state.
     *
     * @param cancelledByChangeLeadId the ID of the user performing the cancellation,
     *                                supplied by the application layer.
     */
    public void cancel(ChangeLeadId cancelledByChangeLeadId) {
        requireOneOf("cancel change", ChangeStatus.DRAFT, ChangeStatus.TEAM_REVIEW);
        this.status = ChangeStatus.CANCELLED;
        actions.toUnmodifiableList().forEach(Action::cancel);
        List<TeamLeadId> teamLeadIds = actions.toUnmodifiableList().stream()
                .flatMap(action -> action.getActiveTeamLeadIds().stream())
                .distinct()
                .toList();
        raiseDomainEvents(new ChangeCancelledEvent(
                id, key, clientCampusId, ownerCampusId, title,
                cancelledByChangeLeadId, teamLeadIds, Instant.now()));
    }

    /**
     * Raises a deletion event for this Change.
     *
     * <p>Deletion is forbidden while execution is in progress.</p>
     *
     * @param deletedByChangeLeadId Change Lead requesting deletion
     */
    public void delete(ChangeLeadId deletedByChangeLeadId) {
        if (this.status == ChangeStatus.IN_PROGRESS)
            throw new InvalidEntityStateTransitionException("Cannot delete a Change that is currently executing.");
        raiseDomainEvents(new ChangeDeletedEvent(this.id, key, deletedByChangeLeadId, Instant.now()));
    }

    /**
     * Records restoration of this soft-deleted Change without altering its
     * business lifecycle. Soft deletion is a visibility concern, not a state
     * transition; a cancelled Change therefore remains cancelled when restored.
     *
     * @param restoredByChangeLeadId Change Lead requesting restoration
     */
    public void restore(ChangeLeadId restoredByChangeLeadId) {
        raiseDomainEvents(new ChangeRestoredEvent(this.id, key, restoredByChangeLeadId, Instant.now()));
    }

    /**
     * Moves the Change into the TEAM_REVIEW phase.
     * Requires at least one Action — a Change with no Actions can never progress
     * past TEAM_REVIEW and would create a permanently blocked state.
     * This transition does not create assignments or notify Team Leads.
     */
    public void startTeamReview() {
        requireOneOf("start team review", ChangeStatus.DRAFT);
        if (actions.isEmpty())
            throw new InvalidEntityStateTransitionException(
                    "Cannot start team review: Change has no Actions. Add at least one Action first.");
        this.status = ChangeStatus.TEAM_REVIEW;
        raiseDomainEvents(new TeamReviewStartedEvent(id, key, title, changeLeadId, Instant.now()));
    }

    /**
     * Submits the Change to the Outsourcing Manager for review.
     * All Actions must be READY_FOR_EXECUTION before this is allowed.
     */
    public void submitToOutsourcingManager() {
        final String operation = "submit change to outsourcing manager review";
        requireOneOf(operation, ChangeStatus.TEAM_REVIEW);
        requireAllActionsReadyForExecution(operation);
        this.status = ChangeStatus.OUTSOURCING_REVIEW;
        Instant occurredOn = Instant.now();
        raiseDomainEvents(new ChangeSubmittedToReviewEvent(id, key, title, changeLeadId,
                riskAssessment.level(), riskAssessment.score(), occurredOn));

    }

    /**
     * Records the Outsourcing Manager's review decision received from the Review Service.
     * <ul>
     *   <li>APPROVED       → AWAITING_SCHEDULING; fires {@link OutsourcingManagerDecisionRecordedEvent}</li>
     *   <li>REJECTED       → CANCELLED; all Actions cascade-cancelled; fires {@link OutsourcingManagerDecisionRecordedEvent}</li>
     *   <li>REQUEST_REWORK → TEAM_REVIEW; approved Actions remain ready until edited;
     *       fires {@link OutsourcingManagerDecisionRecordedEvent}</li>
     * </ul>
     *
     * @param decision      the Outsourcing Manager's decision
     * @param justification free-text reasoning, included in the domain event
     */
    public void recordOutsourcingManagerDecision(ReviewDecision decision, String justification) {
        requireOneOf("applyOutsourcingManagerDecision", ChangeStatus.OUTSOURCING_REVIEW);
        applyOutsourcingDecision(decision);
        Instant occurredOn = Instant.now();
        raiseDomainEvents(new OutsourcingManagerDecisionRecordedEvent(
                id, key, title, clientCampusId, ownerCampusId, changeLeadId,
                decision, justification, occurredOn));
        if (decision == ReviewDecision.APPROVED) {
            raiseDomainEvents(new ChangeApprovedForSchedulingEvent(id, occurredOn));
        }
    }

    /**
     * Confirms that dates have been set in the Schedule Service.
     * Transitions from AWAITING_SCHEDULING to READY_FOR_IMPLEMENTATION.
     *
     * @param externalScheduleId the Schedule Service's schedule identifier, for correlation
     */
    public void markAsScheduled(String externalScheduleId) {
        requireOneOf("markAsScheduled", ChangeStatus.AWAITING_SCHEDULING);
        this.status = ChangeStatus.READY_FOR_IMPLEMENTATION;
        raiseDomainEvents(new ChangeScheduledEvent(
                id, key, title, clientCampusId, ownerCampusId, changeLeadId,
                externalScheduleId, Instant.now()));
    }

    /**
     * Starts execution — transitions the Change and every Action to IN_PROGRESS.
     * Fires a {@link ChangeStartedEvent} so downstream services know work has begun.
     */
    public void startExecution() {
        requireOneOf("start change execution", ChangeStatus.READY_FOR_IMPLEMENTATION);
        this.status = ChangeStatus.IN_PROGRESS;
        actions.toUnmodifiableList().forEach(Action::releaseForExecution);
        List<TeamLeadId> teamLeadIds = actions.toUnmodifiableList().stream()
                .flatMap(action -> action.getActiveTeamLeadIds().stream())
                .distinct()
                .toList();
        raiseDomainEvents(new ChangeStartedEvent(
                id, key, title, clientCampusId, ownerCampusId, changeLeadId, teamLeadIds, Instant.now()));
    }

    /**
     * Marks the Change as fully completed.
     * All Actions must be DONE before this is permitted.
     */
    public void complete() {
        final String operation = "complete change";
        requireOneOf(operation, ChangeStatus.IN_PROGRESS);
        requireAllActionsDone(operation);
        this.status = ChangeStatus.COMPLETED;
        List<TeamLeadId> teamLeadIds = actions.toUnmodifiableList().stream()
                .flatMap(action -> action.getActiveTeamLeadIds().stream())
                .distinct()
                .toList();
        raiseDomainEvents(new ChangeCompletedEvent(
                id, key, title, clientCampusId, ownerCampusId, changeLeadId, teamLeadIds, Instant.now()));
    }

    // =========================================================================
    // Change field updates — permitted in DRAFT and TEAM_REVIEW
    // =========================================================================

    /**
     * Updates the change title while the change is editable.
     *
     * @param newTitle replacement title
     */
    public void updateTitle(Title newTitle) {
        requireEditable();
        this.title = newTitle;
    }

    /**
     * Updates the change description while the change is editable.
     *
     * @param newDescription replacement description
     */
    public void updateDescription(Description newDescription) {
        requireEditable();
        this.description = newDescription;
    }

    /**
     * Updates the client campus association while the Change is editable.
     */
    public void updateClientCampusId(CampusId newCampusId) {
        requireEditable();
        this.clientCampusId = newCampusId;
    }

    /**
     * Updates risk inputs and automatically recalculates the RiskAssessment.
     * RiskAssessment can never be set independently.
     *
     * @param newProbability replacement probability input
     * @param newImpactLevel replacement impact input
     */
    public void updateRisk(Probability newProbability, ImpactLevel newImpactLevel) {
        requireEditable();
        this.probability = newProbability;
        this.impactLevel = newImpactLevel;
        this.riskAssessment = RiskAssessment.of(newProbability, newImpactLevel);
    }

    // =========================================================================
    // Action management — structural (add / remove)
    // =========================================================================

    /**
     * Adds an Action. Only permitted in DRAFT.
     *
     * @param actions actions to add
     */
    public void addActions(Action... actions) {
        requireOneOf("add action to change", ChangeStatus.DRAFT, ChangeStatus.TEAM_REVIEW);
        this.actions.add(actions);
        Arrays.stream(actions).forEach(
                action -> raiseDomainEvents(new ActionAddedEvent(id, action.getId(), action.getKey(), Instant.now()))
        );
    }

    /**
     * Removes one or more Actions from the Change. Permitted in DRAFT and TEAM_REVIEW.
     *
     * @param actionIds action identifiers
     */
    public void removeActions(UUID... actionIds) {
        requireOneOf("remove actions from change", ChangeStatus.DRAFT, ChangeStatus.TEAM_REVIEW);
        List<Action> foundActions = Arrays.stream(actionIds)
                .map(this::findActionOrThrow)
                .toList();
        actions.remove(foundActions.toArray(new Action[0]));
        Instant now = Instant.now();
        foundActions.forEach(action -> raiseDomainEvents(new ActionRemovedEvent(id, action.getId(), action.getKey(), now)));
    }

    // =========================================================================
    // Action management — content edits (delegated through aggregate root)
    // =========================================================================

    /**
     * Atomically updates supplied Action fields. Editing reviewed content opens
     * a new review attempt for every non-rejected active reviewer.
     *
     * @param actionId        action identifier
     * @param newTitle        replacement title, or {@code null}
     * @param newDescription  replacement description, or {@code null}
     * @param newRollbackPlan replacement rollback plan, or {@code null}
     */
    public void updateAction(UUID actionId,
                             Title newTitle,
                             Description newDescription,
                             RollbackPlan newRollbackPlan) {
        requireOneOf("update action", ChangeStatus.DRAFT, ChangeStatus.TEAM_REVIEW);
        Action action = findActionOrThrow(actionId);
        List<TeamLeadId> reopenedReviewers = action.updateContent(
                newTitle, newDescription, newRollbackPlan, canEditApprovedAction());
        if (!reopenedReviewers.isEmpty()) {
            raiseDomainEvents(new ActionReviewReopenedEvent(
                    id, key, actionId, action.getKey(), reopenedReviewers, Instant.now()));
        }
    }

    // =========================================================================
    // Action management — team lead review cycle
    // =========================================================================

    /**
     * Assigns one or more team leads to an Action for review.
     * Only permitted while the Change is in TEAM_REVIEW.
     *
     * @param actionId    action identifier
     * @param teamLeadIds assigned Team Lead identifiers
     */
    public void assignTeamLeadsToAction(UUID actionId, TeamLeadId... teamLeadIds) {
        requireOneOf("assign team leads to action", ChangeStatus.TEAM_REVIEW);
        Action action = findActionOrThrow(actionId);
        List<ReviewAssignment> assignments = action.assignTeamLeads(teamLeadIds);
        Instant now = Instant.now();
        assignments.forEach(assignment -> raiseDomainEvents(new TeamLeadAssignedToActionEvent(
                id, key, actionId, action.getKey(), assignment.getId(), null, assignment.getTeamLeadId(),
                TeamLeadAssignmentReason.INITIAL_ASSIGNMENT,
                now)));
    }

    /**
     * Unassigns one or more pending team leads from an Action (rollback of mistaken assignment).
     * Only permitted while the Change is in TEAM_REVIEW.
     *
     * @param actionId    action identifier
     * @param teamLeadIds team leads to unassign
     */
    public void unassignTeamLeadsFromAction(UUID actionId, TeamLeadId... teamLeadIds) {
        requireOneOf("unassign team leads from action", ChangeStatus.TEAM_REVIEW);
        Action action = findActionOrThrow(actionId);
        List<ReviewAssignment> removed = action.unassignTeamLeads(teamLeadIds);
        List<TeamLeadId> unassignedIds = removed.stream()
                .map(ReviewAssignment::getTeamLeadId)
                .toList();
        raiseDomainEvents(new TeamLeadsUnassignedFromActionEvent(
                id, key, action.getId(), action.getKey(), unassignedIds, Instant.now()));
    }

    /**
     * Replaces one or more rejected team-lead assignments and preserves their lineage.
     * The assignment events target only the replacement Team Leads.
     *
     * @param actionId     action identifier
     * @param replacements replacement pairs to apply
     */
    public void replaceRejectedTeamLeadsOnAction(UUID actionId, TeamLeadReplacement... replacements) {
        requireOneOf("replace rejected team leads on action", ChangeStatus.TEAM_REVIEW);
        Action action = findActionOrThrow(actionId);
        List<ReviewAssignment> added = action.replaceRejectedTeamLeads(replacements);
        Instant now = Instant.now();
        added.forEach(replacement -> raiseDomainEvents(new TeamLeadAssignedToActionEvent(
                id, key, actionId, action.getKey(), replacement.getId(), replacement.getPreviousAssignmentId().value(),
                replacement.getTeamLeadId(),
                TeamLeadAssignmentReason.REJECTED_TEAM_LEAD_REPLACEMENT, now)));
    }

    /**
     * Requests a reminder for all Team Leads who currently have a pending review assignment.
     * Only permitted while the Change is in TEAM_REVIEW.
     * <p>
     * This operation creates no assignments and changes no review state. Initial,
     * replacement, and reopened assignments are already announced when created;
     * this method is only an explicit resend/reminder.
     * <p>
     * Fires one {@link PendingTeamLeadsReminderRequestedEvent} carrying all pending
     * (actionId, teamLeadId) pairs. The Notification Service sends one message per entry.
     *
     * @throws InvalidEntityStateTransitionException if no active assignment is pending
     */
    public void remindPendingTeamLeads() {
        requireOneOf("remind pending team leads", ChangeStatus.TEAM_REVIEW);
        List<PendingTeamLeadsReminderRequestedEvent.PendingAssignment> pending =
                actions.toUnmodifiableList().stream()
                        .flatMap(action -> pendingAssignmentsFor(action).stream())
                        .toList();
        requestReminders(pending);
    }

    /**
     * Records a team lead's review decision on an Action.
     * Only permitted while the Change is in TEAM_REVIEW.
     *
     * @param actionId      reviewed action identifier
     * @param teamLeadId    Team Lead recording the decision
     * @param decision      recorded review decision
     * @param justification decision justification
     */
    public void recordTeamLeadDecisionOnAction(UUID actionId,
                                               TeamLeadId teamLeadId,
                                               ReviewDecision decision,
                                               String justification) {
        requireOneOf("record team lead decision on action", ChangeStatus.TEAM_REVIEW);
        Action action = findActionOrThrow(actionId);
        ReviewAssignment assignment = action.recordTeamLeadDecision(teamLeadId, decision, justification);
        raiseDomainEvents(new TeamLeadDecisionRecordedEvent(
                id,
                key,
                title,
                clientCampusId,
                ownerCampusId,
                changeLeadId,
                action.getId(),
                action.getKey(),
                action.getTitle(),
                assignment.getId(),
                action.getStatus(),
                teamLeadId,
                decision,
                justification,
                Instant.now()));
    }

    /**
     * Auto-rejects an Action's pending team lead assignment after the 48-hour SLA timeout.
     * Only permitted while the Change is in TEAM_REVIEW.
     *
     * @param actionId   action identifier
     * @param teamLeadId Team Lead whose pending assignment timed out
     */
    public void autoRejectAssignmentTimeout(UUID actionId, TeamLeadId teamLeadId) {
        requireOneOf("auto reject timeout assignment on action", ChangeStatus.TEAM_REVIEW);
        Action action = findActionOrThrow(actionId);
        action.autoRejectTimeoutAssignment(teamLeadId);
        raiseDomainEvents(new TeamLeadAssignmentAutoRejectedEvent(
                id,
                key,
                title,
                clientCampusId,
                ownerCampusId,
                changeLeadId,
                action.getId(),
                action.getKey(),
                action.getTitle(),
                teamLeadId,
                Action.AUTO_REJECT_TIMEOUT_REASON,
                Instant.now()));
    }

    // =========================================================================
    // Action management — execution
    // =========================================================================

    /**
     * Marks an Action as fully completed by the assigned team lead.
     * Only permitted while the Change is IN_PROGRESS.
     * Once all Actions are DONE, the Change Lead may call {@link #complete()}.
     *
     * @param actionId             action identifier
     * @param requestingTeamLeadId Team Lead requesting completion
     */
    public void markActionAsDone(UUID actionId, TeamLeadId requestingTeamLeadId) {
        requireOneOf("mark action as done", ChangeStatus.IN_PROGRESS);
        Action action = findActionOrThrow(actionId);
        action.markAsDone(requestingTeamLeadId);
        raiseDomainEvents(new ActionCompletedEvent(
                id,
                key,
                title,
                clientCampusId,
                ownerCampusId,
                changeLeadId,
                action.getId(),
                action.getKey(),
                action.getTitle(),
                action.getActiveTeamLeadIds(),
                Instant.now()));
    }

    // =========================================================================
    // Attachment management
    // =========================================================================

    /**
     * Adds attachments while the Change is being prepared or reviewed.
     *
     * @param attachments attachments to add
     */
    public void addAttachments(Attachment... attachments) {
        requireOneOf("add attachment to change", ChangeStatus.DRAFT, ChangeStatus.TEAM_REVIEW);
        this.attachments.add(attachments);
        Arrays.stream(attachments).forEach(attachment ->
                raiseDomainEvents(new AttachmentAddedEvent(id, attachment.getId(), Instant.now()))
        );

    }


    /**
     * Removes one or more attachments while the Change is being prepared or reviewed.
     *
     * @param attachmentIds attachment identifiers
     */
    public void removeAttachments(UUID... attachmentIds) {
        requireOneOf("remove attachments from change", ChangeStatus.DRAFT, ChangeStatus.TEAM_REVIEW);
        List<Attachment> foundAttachments = Arrays.stream(attachmentIds)
                .map(this::findAttachmentOrThrow)
                .toList();
        attachments.remove(foundAttachments.toArray(new Attachment[0]));
        Instant now = Instant.now();
        foundAttachments.forEach(attachment -> raiseDomainEvents(new AttachmentRemovedEvent(id, attachment.getId(), now)));
    }

    // =========================================================================
    // Getters — no public setters exist
    // =========================================================================

    //region Getters

    /**
     * Returns the immutable business key.
     *
     * @return change key
     */
    public ChangeKey getKey() {
        return key;
    }

    /**
     * Returns the current title.
     *
     * @return title
     */
    public Title getTitle() {
        return title;
    }

    /**
     * Returns the current description.
     *
     * @return description
     */
    public Description getDescription() {
        return description;
    }

    public CampusId getClientCampusId() {
        return clientCampusId;
    }

    public CampusId getOwnerCampusId() {
        return ownerCampusId;
    }

    /**
     * Returns the current lifecycle status.
     *
     * @return change status
     */
    public ChangeStatus getStatus() {
        return status;
    }

    /**
     * Returns the probability risk input.
     *
     * @return probability
     */
    public Probability getProbability() {
        return probability;
    }

    /**
     * Returns the impact risk input.
     *
     * @return impact level
     */
    public ImpactLevel getImpactLevel() {
        return impactLevel;
    }

    /**
     * Returns the derived risk assessment.
     *
     * @return risk assessment
     */
    public RiskAssessment getRiskAssessment() {
        return riskAssessment;
    }

    /**
     * Returns the owning Change Lead identifier.
     *
     * @return Change Lead identifier
     */
    public ChangeLeadId getChangeLeadId() {
        return changeLeadId;
    }

    /**
     * Returns when the change was created.
     *
     * @return creation timestamp
     */
    public Instant getCreatedAt() {
        return createdAt;
    }

    /**
     * Returns an immutable view of actions in this aggregate.
     *
     * @return action list
     */
    public List<Action> getActions() {
        return actions.toUnmodifiableList();
    }

    /**
     * Returns an immutable view of attachments in this aggregate.
     *
     * @return attachment list
     */
    public List<Attachment> getAttachments() {
        return attachments.toUnmodifiableList();
    }
    //endregion

    // =========================================================================
    // Private guards and helpers
    // =========================================================================

    //region Private guards and helpers
    private void requireOneOf(String operation, ChangeStatus... allowed) {
        if (Arrays.stream(allowed).anyMatch(changeStatus -> this.status == changeStatus))
            return;
        throw new InvalidEntityStateTransitionException(
                "Operation '" + operation + "' is not permitted when status is [" + this.status + "]. "
                        + "Allowed: " + Arrays.toString(allowed));
    }

    private void requireEditable() {
        if (this.status != ChangeStatus.DRAFT && this.status != ChangeStatus.TEAM_REVIEW)
            throw new InvalidEntityStateTransitionException(
                    "Change fields can only be edited or cancelled in DRAFT or TEAM_REVIEW status. Current: "
                            + this.status);
    }

    private void requireAllActionsReadyForExecution(String operation) {
        if (!this.actions.areReadyForExecution())
            throw new InvalidEntityStateTransitionException(
                    "Operation '" + operation + "' is not permitted. All Actions must be "
                            + "READY_FOR_EXECUTION.");
    }

    private void requireAllActionsDone(String operation) {
        if (!this.actions.areDone())
            throw new InvalidEntityStateTransitionException(
                    "Operation '" + operation + "' is not permitted, All Actions must be DONE.");
    }

    private List<PendingTeamLeadsReminderRequestedEvent.PendingAssignment> pendingAssignmentsFor(
            Action action) {
        if (action.getStatus() != ActionStatus.IN_REVIEW)
            return List.of();
        return action.getPendingActiveTeamLeadIds().stream()
                .map(teamLeadId -> new PendingTeamLeadsReminderRequestedEvent.PendingAssignment(
                        action.getId(), action.getKey(), action.getTitle(), teamLeadId))
                .toList();
    }

    private void requestReminders(
            List<PendingTeamLeadsReminderRequestedEvent.PendingAssignment> pending) {
        if (pending.isEmpty())
            throw new InvalidEntityStateTransitionException(
                    "Cannot send reminders: no pending Team Lead assignments exist.");
        raiseDomainEvents(new PendingTeamLeadsReminderRequestedEvent(
                id, key, title, clientCampusId, ownerCampusId, pending, Instant.now()));
    }
    //endregion

    /**
     * Applies the Outsourcing Manager's decision to the Change status and cascades
     * the appropriate state change to all Actions.
     * <ul>
     *   <li>APPROVED       — Change awaits scheduling; Actions stay READY_FOR_EXECUTION</li>
     *   <li>REJECTED       — Change is permanently canceled; all Actions cascade-cancelled</li>
     *   <li>REQUEST_REWORK — Change returns directly to TEAM_REVIEW; approved Actions
     *       stay ready. Only an edited Action is reopened for review.</li>
     * </ul>
     */
    private void applyOutsourcingDecision(ReviewDecision decision) {
        switch (decision) {
            case APPROVED -> this.status = ChangeStatus.AWAITING_SCHEDULING;
            case REJECTED -> {
                this.status = ChangeStatus.CANCELLED;
                this.actions.toUnmodifiableList().forEach(Action::cancel);
            }
            case REQUEST_REWORK -> this.status = ChangeStatus.TEAM_REVIEW;
            default -> throw new InvalidEntityStateTransitionException(
                    "Unsupported ReviewDecision encountered: " + decision);
        }
    }

    private boolean canEditApprovedAction() {
        return this.status == ChangeStatus.TEAM_REVIEW;
    }

    /**
     * Finds an action by ID.
     *
     * @param actionId action identifier
     * @return matching action
     * @throws EntityNotFoundException if not found.
     */
    public Action findActionOrThrow(UUID actionId) {
        return actions.findById(actionId)
                .orElseThrow(() -> new EntityNotFoundException("Action", actionId));
    }

    /**
     * Finds an attachment by ID.
     *
     * @param attachmentId attachment identifier
     * @return matching attachment
     * @throws EntityNotFoundException if not found.
     */
    public Attachment findAttachmentOrThrow(UUID attachmentId) {
        return attachments.findById(attachmentId)
                .orElseThrow(() -> new EntityNotFoundException("Attachment", attachmentId));
    }


    // =========================================================================
    // Step Builder — compile-time enforcement of all mandatory fields
    // =========================================================================

    /**
     * Builder step that captures the immutable change key.
     */
    public interface KeyStep {
        /**
         * Sets the change business key.
         *
         * @param key change business key
         * @return next builder step
         */
        TitleStep key(ChangeKey key);
    }

    /**
     * Builder step that captures the change title.
     */
    public interface TitleStep {
        /**
         * Sets the change title.
         *
         * @param title change title
         * @return next builder step
         */
        DescriptionStep title(Title title);
    }

    /**
     * Builder step that captures the change description.
     */
    public interface DescriptionStep {
        /**
         * Sets the change description.
         *
         * @param description change description
         * @return next builder step
         */
        ProbabilityStep description(Description description);
    }

    /**
     * Builder step that captures the probability input.
     */
    public interface ProbabilityStep {
        /**
         * Sets the change probability input.
         *
         * @param probability probability input
         * @return next builder step
         */
        ImpactLevelStep probability(Probability probability);
    }

    /**
     * Builder step that captures the impact input.
     */
    public interface ImpactLevelStep {
        /**
         * Sets the change impact input.
         *
         * @param impactLevel impact input
         * @return next builder step
         */
        ClientCampusIdStep impactLevel(ImpactLevel impactLevel);
    }

    /**
     * Builder step that captures the client campus identifier.
     */
    public interface ClientCampusIdStep {
        /**
         * Sets the campus of the client that requested the Change.
         *
         * @param clientCampusId client campus identifier
         * @return next builder step
         */
        OwnerCampusIdStep clientCampusId(CampusId clientCampusId);
    }

    /**
     * Builder step that captures the immutable owner-campus snapshot.
     */
    public interface OwnerCampusIdStep {
        /**
         * Sets the campus snapshot of the Change Lead that owns the Change.
         *
         * @param ownerCampusId owner campus identifier
         * @return next builder step
         */
        ChangeLeadIdStep ownerCampusId(CampusId ownerCampusId);
    }

    /**
     * Builder step that captures the owning Change Lead.
     */
    public interface ChangeLeadIdStep {
        /**
         * Sets the owning Change Lead identifier.
         *
         * @param changeLeadId Change Lead identifier
         * @return terminal builder step
         */
        TerminalStep changeLeadId(ChangeLeadId changeLeadId);
    }

    /**
     * Final builder step that creates the change.
     */
    public interface TerminalStep {
        /**
         * Creates the change after all mandatory fields have been provided.
         *
         * @return new change aggregate
         */
        Change build();
    }

    private static final class CreateChangeSteps
            implements KeyStep, TitleStep, DescriptionStep, ProbabilityStep,
            ImpactLevelStep, ClientCampusIdStep, OwnerCampusIdStep, ChangeLeadIdStep, TerminalStep {

        private ChangeKey key;
        private Title title;
        private Description description;
        private Probability probability;
        private ImpactLevel impactLevel;
        private CampusId clientCampusId;
        private CampusId ownerCampusId;
        private ChangeLeadId changeLeadId;

        /**
         * Sets the business key.
         *
         * @param key change business key
         * @return new command instance
         */
        @Override
        public TitleStep key(ChangeKey key) {
            this.key = key;
            return this;
        }

        @Override
        public DescriptionStep title(Title title) {
            this.title = title;
            return this;
        }

        @Override
        public ProbabilityStep description(Description d) {
            this.description = d;
            return this;
        }

        @Override
        public ImpactLevelStep probability(Probability p) {
            this.probability = p;
            return this;
        }

        @Override
        public ClientCampusIdStep impactLevel(ImpactLevel il) {
            this.impactLevel = il;
            return this;
        }

        @Override
        public OwnerCampusIdStep clientCampusId(CampusId clientCampusId) {
            this.clientCampusId = clientCampusId;
            return this;
        }

        @Override
        public ChangeLeadIdStep ownerCampusId(CampusId ownerCampusId) {
            this.ownerCampusId = ownerCampusId;
            return this;
        }

        /**
         * Sets the Change Lead identifier.
         *
         * @param changeLeadId Change Lead identifier
         * @return new command instance
         */
        @Override
        public TerminalStep changeLeadId(ChangeLeadId changeLeadId) {
            this.changeLeadId = changeLeadId;
            return this;
        }

        /**
         * Builds the aggregate instance.
         *
         * @return new command instance
         */
        @Override
        public Change build() {
            return new Change(key, title, description, clientCampusId, ownerCampusId,
                    probability, impactLevel, changeLeadId);
        }
    }
}
