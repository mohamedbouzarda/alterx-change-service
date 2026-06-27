package org.dxc.changeservice.change.domain.entities;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.change.domain.events.*;
import org.dxc.changeservice.change.domain.exceptions.InvalidAssignmentStateException;
import org.dxc.changeservice.change.domain.valueobjects.AttachmentExtension;
import org.dxc.changeservice.change.domain.valueobjects.AttachmentName;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Description;
import org.dxc.changeservice.change.domain.valueobjects.RollbackPlan;
import org.dxc.changeservice.change.domain.valueobjects.Title;
import org.dxc.changeservice.seedwork.domain.events.IDomainEvent;
import org.dxc.changeservice.seedwork.domain.exceptions.EntityNotFoundException;
import org.dxc.changeservice.seedwork.domain.exceptions.InvalidEntityStateTransitionException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.dxc.changeservice.change.domain.entities.ChangeDomainTestFixtures.CHANGE_LEAD_ID;
import static org.dxc.changeservice.change.domain.entities.ChangeDomainTestFixtures.OTHER_TEAM_LEAD_ID;
import static org.dxc.changeservice.change.domain.entities.ChangeDomainTestFixtures.TEAM_LEAD_ID;
import static org.dxc.changeservice.change.domain.entities.ChangeDomainTestFixtures.action;
import static org.dxc.changeservice.change.domain.entities.ChangeDomainTestFixtures.draftChange;
import static org.dxc.changeservice.change.domain.entities.ChangeDomainTestFixtures.readyForImplementationChangeWithApprovedAction;
import static org.dxc.changeservice.change.domain.entities.ChangeDomainTestFixtures.outsourcingReviewChangeWithApprovedAction;
import static org.dxc.changeservice.change.domain.entities.ChangeDomainTestFixtures.teamReviewChangeWith;

@DisplayName("Change aggregate domain rules")
class ChangeTest {

    @Test
    void given_valid_mandatory_fields_when_change_is_created_then_it_starts_as_draft_and_raises_created_event() {
        Change change = draftChange();

        assertThat(change.getStatus()).isEqualTo(ChangeStatus.DRAFT);
        assertThat(change.getRiskAssessment().score()).isEqualTo(12);
        assertThat(change.getRiskAssessment().level()).isEqualTo(RiskLevel.HIGH);
        assertThat(change.getCreatedAt()).isNotNull();

        List<IDomainEvent> events = change.pullDomainEvents();
        assertThat(events).singleElement().isInstanceOf(ChangeCreatedEvent.class);
        assertThat(change.pullDomainEvents()).isEmpty();
    }

    @Test
    void given_draft_change_when_risk_inputs_are_updated_then_risk_assessment_is_recalculated() {
        Change change = draftChange();

        change.updateRisk(Probability.VERY_LIKELY, ImpactLevel.CATASTROPHIC);

        assertThat(change.getProbability()).isEqualTo(Probability.VERY_LIKELY);
        assertThat(change.getImpactLevel()).isEqualTo(ImpactLevel.CATASTROPHIC);
        assertThat(change.getRiskAssessment().score()).isEqualTo(25);
        assertThat(change.getRiskAssessment().level()).isEqualTo(RiskLevel.CRITICAL);
    }

    @Test
    void given_editable_change_when_title_and_description_are_updated_then_fields_change() {
        Change change = draftChange();

        change.updateTitle(Title.of("Updated change"));
        change.updateDescription(Description.required("Updated description"));

        assertThat(change.getTitle()).isEqualTo(Title.of("Updated change"));
        assertThat(change.getDescription()).isEqualTo(Description.required("Updated description"));
    }

    @Test
    void given_draft_change_without_actions_when_sent_to_team_review_then_transition_is_rejected() {
        Change change = draftChange();

        assertThatThrownBy(change::sendToTeamReview)
                .isInstanceOf(InvalidEntityStateTransitionException.class)
                .hasMessageContaining("Change has no Actions");
    }

    @Test
    void given_draft_change_with_actions_when_sent_to_team_review_then_status_changes_and_actions_remain_draft() {
        Action action = action("Prepare release");
        Change change = draftChange();
        change.clearDomainEvents();

        change.addActions(action);
        change.sendToTeamReview();

        assertThat(change.getStatus()).isEqualTo(ChangeStatus.TEAM_REVIEW);
        assertThat(action.getStatus()).isEqualTo(ActionStatus.DRAFT);
        List<IDomainEvent> events = change.pullDomainEvents();
        assertThat(events).hasSize(2);
        assertThat(events).anyMatch(e -> e instanceof ActionAddedEvent);
        assertThat(events).anyMatch(e -> e instanceof TeamReviewStartedEvent);
    }

    @Test
    void given_draft_change_with_action_when_action_is_removed_then_action_is_removed_and_event_is_raised() {
        Action action = action("Remove action");
        Change change = draftChange();
        change.addActions(action);
        change.clearDomainEvents();

        change.removeAction(action.getId());

        assertThat(change.getActions()).isEmpty();
        assertThat(change.pullDomainEvents()).singleElement().isInstanceOf(ActionRemovedEvent.class);
    }

    @Test
    void given_team_review_change_when_same_action_is_assigned_twice_before_decision_then_assignment_is_rejected() {
        Action action = action("Patch service");
        Change change = teamReviewChangeWith(action);

        change.assignTeamLeadToAction(action.getId(), TEAM_LEAD_ID);

        assertThatThrownBy(() -> change.assignTeamLeadToAction(action.getId(), TEAM_LEAD_ID))
                .isInstanceOf(InvalidEntityStateTransitionException.class)
                .hasMessageContaining("not permitted when status is [IN_REVIEW]");
    }

    @Test
    void given_team_review_action_when_team_lead_approves_then_action_becomes_ready_for_execution() {
        Action action = action("Update configuration");
        Change change = teamReviewChangeWith(action);

        change.assignTeamLeadToAction(action.getId(), TEAM_LEAD_ID);
        change.recordTeamLeadDecisionOnAction(action.getId(), TEAM_LEAD_ID, ReviewDecision.APPROVED, "Looks good");

        assertThat(action.getStatus()).isEqualTo(ActionStatus.READY_FOR_EXECUTION);
        assertThat(action.getTeamLeadAssignments())
                .singleElement()
                .satisfies(assignment -> {
                    assertThat(assignment.isPending()).isFalse();
                    assertThat(assignment.getDecisionStatus()).isEqualTo(ReviewDecision.APPROVED);
                    assertThat(assignment.getJustification()).isEqualTo("Looks good");
                    assertThat(assignment.getReviewedAt()).isNotNull();
                });
    }

    @Test
    void given_team_review_action_when_team_lead_decides_then_change_lead_notification_event_is_raised() {
        Action action = action("Notify change lead");
        Change change = teamReviewChangeWith(action);
        change.assignTeamLeadToAction(action.getId(), TEAM_LEAD_ID);
        change.clearDomainEvents();

        change.recordTeamLeadDecisionOnAction(action.getId(), TEAM_LEAD_ID, ReviewDecision.APPROVED, "Ready");

        assertThat(change.pullDomainEvents())
                .singleElement()
                .isInstanceOfSatisfying(TeamLeadDecisionRecordedEvent.class, event -> {
                    assertThat(event.getAggregateRootId()).isEqualTo(change.getId());
                    assertThat(event.getChangeKey()).isEqualTo(change.getKey());
                    assertThat(event.getChangeTitle()).isEqualTo(change.getTitle());
                    assertThat(event.getChangeLeadId()).isEqualTo(CHANGE_LEAD_ID);
                    assertThat(event.getActionId()).isEqualTo(action.getId());
                    assertThat(event.getActionTitle()).isEqualTo(action.getTitle());
                    assertThat(event.getTeamLeadId()).isEqualTo(TEAM_LEAD_ID);
                    assertThat(event.getDecision()).isEqualTo(ReviewDecision.APPROVED);
                    assertThat(event.getJustification()).isEqualTo("Ready");
                    assertThat(event.getOccurredOn()).isNotNull();
                });
    }

    @Test
    void given_team_review_action_when_team_lead_rejects_then_action_returns_to_pending_assignment_and_can_be_reassigned() {
        Action action = action("Update scripts");
        Change change = teamReviewChangeWith(action);

        change.assignTeamLeadToAction(action.getId(), TEAM_LEAD_ID);
        change.recordTeamLeadDecisionOnAction(action.getId(), TEAM_LEAD_ID, ReviewDecision.REJECTED, "Needs changes");
        change.assignTeamLeadToAction(action.getId(), TEAM_LEAD_ID);

        assertThat(action.getStatus()).isEqualTo(ActionStatus.IN_REVIEW);
        assertThat(action.getTeamLeadAssignments()).hasSize(2);
        assertThat(action.getTeamLeadAssignments().get(1).isPending()).isTrue();
    }

    @Test
    void given_team_review_action_when_assignment_times_out_then_assignment_is_rejected_and_action_returns_to_pending_assignment() {
        Action action = action("Review timeout path");
        Change change = teamReviewChangeWith(action);

        change.assignTeamLeadToAction(action.getId(), TEAM_LEAD_ID);
        change.autoRejectAssignmentTimeout(action.getId(), TEAM_LEAD_ID);

        assertThat(action.getStatus()).isEqualTo(ActionStatus.PENDING_ASSIGNMENT);
        assertThat(action.getTeamLeadAssignments())
                .singleElement()
                .satisfies(assignment -> {
                    assertThat(assignment.getDecisionStatus()).isEqualTo(ReviewDecision.REJECTED);
                    assertThat(assignment.getJustification()).contains("48-hour review timeout");
                });
        assertThat(change.pullDomainEvents())
                .filteredOn(TeamLeadAssignmentAutoRejectedEvent.class::isInstance)
                .singleElement()
                .satisfies(event -> {
                    TeamLeadAssignmentAutoRejectedEvent autoRejectedEvent = (TeamLeadAssignmentAutoRejectedEvent) event;
                    assertThat(autoRejectedEvent.getChangeKey()).isEqualTo(change.getKey());
                    assertThat(autoRejectedEvent.getChangeTitle()).isEqualTo(change.getTitle());
                    assertThat(autoRejectedEvent.getChangeLeadId()).isEqualTo(CHANGE_LEAD_ID);
                    assertThat(autoRejectedEvent.getActionId()).isEqualTo(action.getId());
                    assertThat(autoRejectedEvent.getActionTitle()).isEqualTo(action.getTitle());
                    assertThat(autoRejectedEvent.getTeamLeadId()).isEqualTo(TEAM_LEAD_ID);
                    assertThat(autoRejectedEvent.getReason()).contains("48-hour review timeout");
                    assertThat(autoRejectedEvent.getOccurredOn()).isNotNull();
                });
    }

    @Test
    void given_team_review_action_in_review_when_content_is_updated_then_transition_is_rejected() {
        Action action = action("Locked content");
        Change change = teamReviewChangeWith(action);
        change.assignTeamLeadToAction(action.getId(), TEAM_LEAD_ID);

        assertThatThrownBy(() -> change.updateActionTitle(action.getId(), Title.of("New title")))
                .isInstanceOf(InvalidEntityStateTransitionException.class)
                .hasMessageContaining("DRAFT or PENDING_ASSIGNMENT");
        assertThatThrownBy(() -> change.updateActionDescription(action.getId(), Description.required("New description")))
                .isInstanceOf(InvalidEntityStateTransitionException.class)
                .hasMessageContaining("DRAFT or PENDING_ASSIGNMENT");
        assertThatThrownBy(() -> change.updateActionRollbackPlan(action.getId(), RollbackPlan.required("New rollback")))
                .isInstanceOf(InvalidEntityStateTransitionException.class)
                .hasMessageContaining("DRAFT or PENDING_ASSIGNMENT");
    }

    @Test
    void given_team_review_action_without_pending_assignment_when_decision_is_recorded_then_transition_is_rejected() {
        Action action = action("No assignment");
        Change change = teamReviewChangeWith(action);

        assertThatThrownBy(() -> change.recordTeamLeadDecisionOnAction(
                action.getId(),
                TEAM_LEAD_ID,
                ReviewDecision.APPROVED,
                "Approved"
        ))
                .isInstanceOf(InvalidEntityStateTransitionException.class)
                .hasMessageContaining("record team lead decision");
    }

    @Test
    void given_team_review_action_in_review_when_unknown_team_lead_records_decision_then_assignment_state_exception_is_thrown() {
        Action action = action("Unknown assignment");
        Change change = teamReviewChangeWith(action);
        change.assignTeamLeadToAction(action.getId(), TEAM_LEAD_ID);

        assertThatThrownBy(() -> change.recordTeamLeadDecisionOnAction(
                action.getId(),
                OTHER_TEAM_LEAD_ID,
                ReviewDecision.APPROVED,
                "Approved"
        ))
                .isInstanceOf(InvalidAssignmentStateException.class)
                .hasMessageContaining("No pending assignment found");
    }

    @Test
    void given_team_review_action_in_review_when_null_decision_is_recorded_then_transition_is_rejected() {
        Action action = action("Null decision");
        Change change = teamReviewChangeWith(action);
        change.assignTeamLeadToAction(action.getId(), TEAM_LEAD_ID);

        assertThatThrownBy(() -> change.recordTeamLeadDecisionOnAction(
                action.getId(),
                TEAM_LEAD_ID,
                null,
                "Missing decision"
        ))
                .isInstanceOf(InvalidEntityStateTransitionException.class)
                .hasMessageContaining("null decision");
    }

    @Test
    void given_team_review_change_without_ready_actions_when_submitted_to_outsourcing_then_transition_is_rejected() {
        Action action = action("Not approved yet");
        Change change = teamReviewChangeWith(action);

        assertThatThrownBy(change::submitToOutsourcingManager)
                .isInstanceOf(InvalidEntityStateTransitionException.class)
                .hasMessageContaining("All Actions must be READY_FOR_EXECUTION");
    }

    @Test
    void given_team_review_change_with_all_actions_ready_when_submitted_to_outsourcing_then_status_is_outsourcing_review_and_event_is_raised() {
        Action action = action("Ready action");
        Change change = teamReviewChangeWith(action);
        change.assignTeamLeadToAction(action.getId(), TEAM_LEAD_ID);
        change.recordTeamLeadDecisionOnAction(action.getId(), TEAM_LEAD_ID, ReviewDecision.APPROVED, "Ready");
        change.clearDomainEvents();

        change.submitToOutsourcingManager();

        assertThat(change.getStatus()).isEqualTo(ChangeStatus.OUTSOURCING_REVIEW);
        assertThat(change.getSubmittedAt()).isNotNull();
        assertThat(change.pullDomainEvents()).singleElement().isInstanceOf(ChangeSubmittedToReviewEvent.class);
    }

    @Test
    void given_outsourcing_review_change_when_outsourcing_approves_then_change_awaits_scheduling() {
        Change change = outsourcingReviewChangeWithApprovedAction();

        change.recordOutsourcingManagerDecision(ReviewDecision.APPROVED, "Approved");

        assertThat(change.getStatus()).isEqualTo(ChangeStatus.AWAITING_SCHEDULING);
        assertThat(change.getActions()).allSatisfy(action ->
                assertThat(action.getStatus()).isEqualTo(ActionStatus.READY_FOR_EXECUTION));
    }

    @Test
    void given_outsourcing_review_change_when_outsourcing_rejects_then_change_and_actions_are_cancelled() {
        Change change = outsourcingReviewChangeWithApprovedAction();

        change.recordOutsourcingManagerDecision(ReviewDecision.REJECTED, "Rejected");

        assertThat(change.getStatus()).isEqualTo(ChangeStatus.CANCELLED);
        assertThat(change.getActions()).allSatisfy(action ->
                assertThat(action.getStatus()).isEqualTo(ActionStatus.CANCELLED));
    }

    @Test
    void given_outsourcing_review_change_when_outsourcing_requests_rework_then_change_returns_to_draft_and_actions_need_assignment() {
        Change change = outsourcingReviewChangeWithApprovedAction();

        change.recordOutsourcingManagerDecision(ReviewDecision.REQUEST_REWORK, "Rework");

        assertThat(change.getStatus()).isEqualTo(ChangeStatus.DRAFT);
        assertThat(change.getActions()).allSatisfy(action ->
                assertThat(action.getStatus()).isEqualTo(ActionStatus.PENDING_ASSIGNMENT));
    }

    @Test
    void given_awaiting_scheduling_change_when_marked_as_scheduled_then_change_is_ready_for_implementation() {
        Change change = outsourcingReviewChangeWithApprovedAction();
        change.recordOutsourcingManagerDecision(ReviewDecision.APPROVED, "Approved");

        change.markAsScheduled("schedule-42");

        assertThat(change.getStatus()).isEqualTo(ChangeStatus.READY_FOR_IMPLEMENTATION);
    }

    @Test
    void given_ready_for_implementation_change_when_execution_starts_then_change_and_actions_are_in_progress() {
        Action action = action("Execute action");
        Change change = readyForImplementationChangeWithApprovedAction(action);

        change.startExecution();

        assertThat(change.getStatus()).isEqualTo(ChangeStatus.IN_PROGRESS);
        assertThat(action.getStatus()).isEqualTo(ActionStatus.IN_PROGRESS);
    }

    @Test
    void given_in_progress_change_when_unapproved_team_lead_marks_action_done_then_operation_is_rejected() {
        Action action = action("Restricted execution");
        Change change = readyForImplementationChangeWithApprovedAction(action);
        change.startExecution();

        assertThatThrownBy(() -> change.markActionAsDone(action.getId(), OTHER_TEAM_LEAD_ID))
                .isInstanceOf(InvalidEntityStateTransitionException.class)
                .hasMessageContaining("no APPROVED assignment found");
    }

    @Test
    void given_in_progress_change_when_approved_team_lead_marks_action_done_then_action_is_done() {
        Action action = action("Authorized execution");
        Change change = readyForImplementationChangeWithApprovedAction(action);
        change.startExecution();

        change.markActionAsDone(action.getId(), TEAM_LEAD_ID);

        assertThat(action.getStatus()).isEqualTo(ActionStatus.DONE);
    }

    @Test
    void given_in_progress_change_with_unfinished_actions_when_completed_then_transition_is_rejected() {
        Action action = action("Unfinished action");
        Change change = readyForImplementationChangeWithApprovedAction(action);
        change.startExecution();

        assertThatThrownBy(change::complete)
                .isInstanceOf(InvalidEntityStateTransitionException.class)
                .hasMessageContaining("All Actions must be DONE");
    }

    @Test
    void given_in_progress_change_with_all_actions_done_when_completed_then_change_is_completed_and_event_is_raised() {
        Action action = action("Finished action");
        Change change = readyForImplementationChangeWithApprovedAction(action);
        change.startExecution();
        change.markActionAsDone(action.getId(), TEAM_LEAD_ID);
        change.clearDomainEvents();

        change.complete();

        assertThat(change.getStatus()).isEqualTo(ChangeStatus.COMPLETED);
        assertThat(change.pullDomainEvents()).singleElement().isInstanceOf(ChangeCompletedEvent.class);
    }

    @Test
    void given_non_draft_change_when_cancelled_then_transition_is_rejected() {
        Change change = teamReviewChangeWith(action("Review action"));

        assertThatThrownBy(() -> change.cancel(CHANGE_LEAD_ID))
                .isInstanceOf(InvalidEntityStateTransitionException.class);
    }

    @Test
    void given_draft_change_with_action_when_cancelled_then_change_and_actions_are_cancelled() {
        Action action = action("Cancellable action");
        Change change = draftChange();
        change.addActions(action);

        change.cancel(ChangeLeadId.of("change-lead-2"));

        assertThat(change.getStatus()).isEqualTo(ChangeStatus.CANCELLED);
        assertThat(action.getStatus()).isEqualTo(ActionStatus.CANCELLED);
    }

    @Test
    void given_in_progress_change_when_deleted_then_transition_is_rejected() {
        Action action = action("Delete guard");
        Change change = readyForImplementationChangeWithApprovedAction(action);
        change.startExecution();

        assertThatThrownBy(() -> change.delete(CHANGE_LEAD_ID))
                .isInstanceOf(InvalidEntityStateTransitionException.class)
                .hasMessageContaining("currently executing");
    }

    @Test
    void given_cancelled_change_when_restored_then_status_returns_to_draft_and_actions_return_to_draft() {
        Action action = action("Restore action");
        Change change = draftChange();
        change.addActions(action);
        change.cancel(CHANGE_LEAD_ID);

        change.restore(CHANGE_LEAD_ID);

        assertThat(change.getStatus()).isEqualTo(ChangeStatus.DRAFT);
        assertThat(action.getStatus()).isEqualTo(ActionStatus.DRAFT);
    }

    @Test
    void given_draft_change_when_attachment_is_added_then_attachment_is_part_of_aggregate_and_event_is_raised() {
        Change change = draftChange();
        change.clearDomainEvents();
        Attachment attachment = Attachment.create(
                AttachmentName.of("release-plan"),
                AttachmentExtension.of("PDF"),
                "changes/release-plan.pdf"
        );

        change.addAttachments(attachment);

        assertThat(change.getAttachments()).singleElement().satisfies(added -> {
            assertThat(added.getFilename()).isEqualTo("release-plan.pdf");
            assertThat(added.getStoragePath()).isEqualTo("changes/release-plan.pdf");
        });
        assertThat(change.pullDomainEvents()).singleElement().isInstanceOf(AttachmentAddedEvent.class);
    }

    @Test
    void given_draft_change_with_attachment_when_attachment_is_removed_then_it_is_removed_and_event_is_raised() {
        Change change = draftChange();
        Attachment attachment = Attachment.create(
                AttachmentName.of("rollback-plan"),
                AttachmentExtension.of("pdf"),
                "changes/rollback-plan.pdf"
        );
        change.addAttachments(attachment);
        change.clearDomainEvents();

        change.removeAttachment(attachment.getId());

        assertThat(change.getAttachments()).isEmpty();
        assertThat(change.pullDomainEvents()).singleElement().isInstanceOf(AttachmentRemovedEvent.class);
    }

    @Test
    void given_team_review_change_when_attachment_is_added_then_transition_is_rejected() {
        Change change = teamReviewChangeWith(action("Reviewed action"));
        Attachment attachment = Attachment.create(
                AttachmentName.of("late-file"),
                AttachmentExtension.of("pdf"),
                "changes/late-file.pdf"
        );

        assertThatThrownBy(() -> change.addAttachments(attachment))
                .isInstanceOf(InvalidEntityStateTransitionException.class)
                .hasMessageContaining("add attachment to change");
    }

    @Test
    void given_unknown_action_id_when_action_is_found_then_entity_not_found_is_thrown() {
        Change change = draftChange();

        assertThatThrownBy(() -> change.findActionOrThrow(UUID.randomUUID()))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Action");
    }

    @Test
    void given_unknown_attachment_id_when_attachment_is_found_then_entity_not_found_is_thrown() {
        Change change = draftChange();

        assertThatThrownBy(() -> change.findAttachmentOrThrow(UUID.randomUUID()))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Attachment");
    }

    @Test
    void given_pending_assignments_when_notifications_are_requested_then_bulk_notification_event_contains_pending_pairs() {
        Action action = action("Notify action");
        Change change = teamReviewChangeWith(action);
        change.assignTeamLeadToAction(action.getId(), TEAM_LEAD_ID);
        change.clearDomainEvents();

        change.notifyAssignedTeamLeads();

        assertThat(change.pullDomainEvents())
                .singleElement()
                .isInstanceOfSatisfying(TeamLeadsNotificationRequestedEvent.class, event ->
                        assertThat(event.getPendingAssignments())
                                .singleElement()
                                .satisfies(pending -> {
                                    assertThat(pending.actionId()).isEqualTo(action.getId());
                                    assertThat(pending.teamLeadId()).isEqualTo(TEAM_LEAD_ID);
                                }));
    }

    @Test
    void given_no_pending_assignments_when_notifications_are_requested_then_operation_is_rejected() {
        Change change = teamReviewChangeWith(action("No pending assignment"));

        assertThatThrownBy(change::notifyAssignedTeamLeads)
                .isInstanceOf(InvalidEntityStateTransitionException.class)
                .hasMessageContaining("no Actions are currently IN_REVIEW");
    }

    @Test
    void given_team_review_action_awaiting_assignment_when_content_is_updated_then_action_fields_change() {
        Action action = action("Original action");
        Change change = teamReviewChangeWith(action);

        change.updateActionTitle(action.getId(), Title.of("Updated action"));
        change.updateActionDescription(action.getId(), Description.required("Updated description"));
        change.updateActionRollbackPlan(action.getId(), RollbackPlan.required("Updated rollback"));

        assertThat(action.getTitle()).isEqualTo(Title.of("Updated action"));
        assertThat(action.getDescription()).isEqualTo(Description.required("Updated description"));
        assertThat(action.getRollbackPlan()).isEqualTo(RollbackPlan.required("Updated rollback"));
    }
}
