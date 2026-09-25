package org.dxc.changeservice.change.domain.entities;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.change.domain.enums.TeamLeadAssignmentReason;
import org.dxc.changeservice.change.domain.events.*;
import org.dxc.changeservice.change.domain.exceptions.InvalidAssignmentStateException;
import org.dxc.changeservice.change.domain.valueobjects.AttachmentExtension;
import org.dxc.changeservice.change.domain.valueobjects.AttachmentName;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Description;
import org.dxc.changeservice.change.domain.valueobjects.PreviousAssignmentId;
import org.dxc.changeservice.change.domain.valueobjects.RollbackPlan;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadReplacement;
import org.dxc.changeservice.change.domain.valueobjects.Title;
import org.dxc.changeservice.shared.domain.events.IDomainEvent;
import org.dxc.changeservice.shared.domain.exceptions.DuplicateEntityException;
import org.dxc.changeservice.shared.domain.exceptions.EntityNotFoundException;
import org.dxc.changeservice.shared.domain.exceptions.InvalidEntityStateTransitionException;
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

        assertThatThrownBy(change::startTeamReview)
                .isInstanceOf(InvalidEntityStateTransitionException.class)
                .hasMessageContaining("Change has no Actions");
    }

    @Test
    void given_draft_change_with_actions_when_sent_to_team_review_then_status_changes_and_actions_remain_draft() {
        Action action = action("Prepare release");
        Change change = draftChange();
        change.clearDomainEvents();

        change.addActions(action);
        change.startTeamReview();

        assertThat(change.getStatus()).isEqualTo(ChangeStatus.TEAM_REVIEW);
        assertThat(action.getStatus()).isEqualTo(ActionStatus.DRAFT);
        List<IDomainEvent> events = change.pullDomainEvents();
        assertThat(events).hasSize(2);
        assertThat(events).anyMatch(e -> e instanceof ActionAddedEvent);
        assertThat(events).anyMatch(e -> e instanceof TeamReviewStartedEvent);
    }

    @Test
    void given_draft_change_when_actions_added_then_actions_are_added_and_action_added_events_are_raised() {
        Change change = draftChange();
        Action action1 = action("First Action");
        Action action2 = action("Second Action");

        change.addActions(action1, action2);

        assertThat(change.getActions()).containsExactly(action1, action2);
        List<IDomainEvent> events = change.pullDomainEvents();
        assertThat(events).filteredOn(e -> e instanceof ActionAddedEvent).hasSize(2);
    }

    @Test
    void given_draft_change_with_action_when_action_is_removed_then_action_is_removed_and_event_is_raised() {
        Action action = action("Remove action");
        Change change = draftChange();
        change.addActions(action);
        change.clearDomainEvents();

        change.removeActions(action.getId());

        assertThat(change.getActions()).isEmpty();
        assertThat(change.pullDomainEvents()).singleElement().isInstanceOf(ActionRemovedEvent.class);
    }

    @Test
    void given_multiple_actions_when_removed_in_bulk_then_all_actions_are_removed_and_events_raised() {
        Action action1 = action("Action 1");
        Action action2 = action("Action 2");
        Change change = draftChange();
        change.addActions(action1, action2);
        change.clearDomainEvents();

        change.removeActions(action1.getId(), action2.getId());

        assertThat(change.getActions()).isEmpty();
        assertThat(change.pullDomainEvents()).hasSize(2)
                .allMatch(event -> event instanceof ActionRemovedEvent);
    }

    @Test
    void given_team_review_change_when_same_action_is_assigned_twice_before_decision_then_assignment_is_rejected() {
        Action action = action("Patch service");
        Change change = teamReviewChangeWith(action);

        change.assignTeamLeadsToAction(action.getId(), TEAM_LEAD_ID);

        assertThatThrownBy(() -> change.assignTeamLeadsToAction(action.getId(), TEAM_LEAD_ID))
                .isInstanceOf(DuplicateEntityException.class)
                .hasMessageContaining("already has an active assignment");
    }

    @Test
    void given_team_review_action_when_team_lead_approves_then_action_becomes_ready_for_execution() {
        Action action = action("Update configuration");
        Change change = teamReviewChangeWith(action);

        change.assignTeamLeadsToAction(action.getId(), TEAM_LEAD_ID);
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
        change.assignTeamLeadsToAction(action.getId(), TEAM_LEAD_ID);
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
                    assertThat(event.getActionKey()).isEqualTo(action.getKey());
                    assertThat(event.getActionTitle()).isEqualTo(action.getTitle());
                    assertThat(event.getAssignmentId()).isEqualTo(action.getTeamLeadAssignments().getFirst().getId());
                    assertThat(event.getResultingActionStatus()).isEqualTo(ActionStatus.READY_FOR_EXECUTION);
                    assertThat(event.getTeamLeadId()).isEqualTo(TEAM_LEAD_ID);
                    assertThat(event.getDecision()).isEqualTo(ReviewDecision.APPROVED);
                    assertThat(event.getJustification()).isEqualTo("Ready");
                    assertThat(event.getOccurredOn()).isNotNull();
                });
    }

    @Test
    void given_rejected_assignment_when_replaced_then_only_replacement_lead_is_targeted() {
        Action action = action("Update scripts");
        Change change = teamReviewChangeWith(action);

        change.assignTeamLeadsToAction(action.getId(), TEAM_LEAD_ID);
        change.recordTeamLeadDecisionOnAction(action.getId(), TEAM_LEAD_ID, ReviewDecision.REJECTED, "Needs changes");
        UUID rejectedAssignmentId = action.getTeamLeadAssignments().getFirst().getId();
        change.clearDomainEvents();

        change.replaceRejectedTeamLeadsOnAction(
                action.getId(),
                TeamLeadReplacement.of(PreviousAssignmentId.of(rejectedAssignmentId), OTHER_TEAM_LEAD_ID));

        assertThat(action.getStatus()).isEqualTo(ActionStatus.IN_REVIEW);
        assertThat(action.getTeamLeadAssignments()).hasSize(2);
        assertThat(action.getTeamLeadAssignments().get(1)).satisfies(replacement -> {
            assertThat(replacement.isPending()).isTrue();
            assertThat(replacement.getTeamLeadId()).isEqualTo(OTHER_TEAM_LEAD_ID);
            assertThat(replacement.getPreviousAssignmentId()).isNotNull();
            assertThat(replacement.getPreviousAssignmentId().value()).isEqualTo(rejectedAssignmentId);
        });
        assertThat(change.pullDomainEvents())
                .singleElement()
                .isInstanceOfSatisfying(TeamLeadAssignedToActionEvent.class, event -> {
                    assertThat(event.getTeamLeadId()).isEqualTo(OTHER_TEAM_LEAD_ID);
                    assertThat(event.getActionKey()).isEqualTo(action.getKey());
                    assertThat(event.getPreviousAssignmentId()).isEqualTo(rejectedAssignmentId);
                    assertThat(event.getAssignmentReason())
                            .isEqualTo(TeamLeadAssignmentReason.REJECTED_TEAM_LEAD_REPLACEMENT);
                });
    }

    @Test
    void given_action_with_multiple_team_leads_when_all_approve_then_only_that_action_becomes_ready() {
        Action reviewedAction = action("Reviewed independently");
        Action untouchedAction = action("Untouched action");
        Change change = teamReviewChangeWith(reviewedAction, untouchedAction);

        change.assignTeamLeadsToAction(reviewedAction.getId(), TEAM_LEAD_ID);
        change.assignTeamLeadsToAction(reviewedAction.getId(), OTHER_TEAM_LEAD_ID);
        change.recordTeamLeadDecisionOnAction(
                reviewedAction.getId(), TEAM_LEAD_ID, ReviewDecision.APPROVED, "Approved by first lead");

        assertThat(reviewedAction.getStatus()).isEqualTo(ActionStatus.IN_REVIEW);
        assertThat(untouchedAction.getStatus()).isEqualTo(ActionStatus.DRAFT);
        assertThat(untouchedAction.getTeamLeadAssignments()).isEmpty();

        change.recordTeamLeadDecisionOnAction(
                reviewedAction.getId(), OTHER_TEAM_LEAD_ID, ReviewDecision.APPROVED, "Approved by second lead");

        assertThat(reviewedAction.getStatus()).isEqualTo(ActionStatus.READY_FOR_EXECUTION);
        assertThat(untouchedAction.getStatus()).isEqualTo(ActionStatus.DRAFT);
        assertThat(untouchedAction.getTeamLeadAssignments()).isEmpty();
    }

    @Test
    void given_multiple_reviewers_when_one_rejects_then_only_rejected_slot_is_replaced() {
        TeamLeadId pendingLead = TeamLeadId.of("pending-team-lead");
        TeamLeadId replacementLead = TeamLeadId.of("replacement-team-lead");
        Action action = action("Multiple reviewer replacement");
        Change change = teamReviewChangeWith(action);
        change.assignTeamLeadsToAction(action.getId(), TEAM_LEAD_ID);
        change.assignTeamLeadsToAction(action.getId(), OTHER_TEAM_LEAD_ID);
        change.assignTeamLeadsToAction(action.getId(), pendingLead);
        change.recordTeamLeadDecisionOnAction(
                action.getId(), TEAM_LEAD_ID, ReviewDecision.APPROVED, "Approved");
        change.recordTeamLeadDecisionOnAction(
                action.getId(), OTHER_TEAM_LEAD_ID, ReviewDecision.REJECTED, "Replace me");
        UUID rejectedAssignmentId = action.getTeamLeadAssignments().get(1).getId();

        assertThat(action.getStatus()).isEqualTo(ActionStatus.IN_REVIEW);
        assertThat(action.getApprovedCount()).isEqualTo(1);
        assertThat(action.getPendingReviewCount()).isEqualTo(1);
        assertThat(action.getReplacementRequiredCount()).isEqualTo(1);
        change.replaceRejectedTeamLeadsOnAction(
                action.getId(),
                TeamLeadReplacement.of(PreviousAssignmentId.of(rejectedAssignmentId), replacementLead));
        change.recordTeamLeadDecisionOnAction(
                action.getId(), pendingLead, ReviewDecision.APPROVED, "Approved");

        assertThat(action.getStatus()).isEqualTo(ActionStatus.IN_REVIEW);
        assertThat(action.getTeamLeadAssignments().getFirst().getDecisionStatus())
                .isEqualTo(ReviewDecision.APPROVED);

        change.recordTeamLeadDecisionOnAction(
                action.getId(), replacementLead, ReviewDecision.APPROVED, "Replacement approved");

        assertThat(action.getStatus()).isEqualTo(ActionStatus.READY_FOR_EXECUTION);
        assertThat(action.getApprovedCount()).isEqualTo(3);
        assertThat(action.getPendingReviewCount()).isZero();
        assertThat(action.getReplacementRequiredCount()).isZero();
        assertThat(action.getTeamLeadAssignments()).hasSize(4);
    }

    @Test
    void given_team_review_action_when_assignment_times_out_then_assignment_requires_replacement_and_action_stays_in_review() {
        Action action = action("Review timeout path");
        Change change = teamReviewChangeWith(action);

        change.assignTeamLeadsToAction(action.getId(), TEAM_LEAD_ID);
        change.autoRejectAssignmentTimeout(action.getId(), TEAM_LEAD_ID);

        assertThat(action.getStatus()).isEqualTo(ActionStatus.IN_REVIEW);
        assertThat(action.getReplacementRequiredCount()).isEqualTo(1);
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
                    assertThat(autoRejectedEvent.getActionKey()).isEqualTo(action.getKey());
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
        change.assignTeamLeadsToAction(action.getId(), TEAM_LEAD_ID);

        assertThatThrownBy(() -> change.updateAction(action.getId(), Title.of("New title"), null, null))
                .isInstanceOf(InvalidEntityStateTransitionException.class)
                .hasMessageContaining("active rework request");
        assertThatThrownBy(() -> change.updateAction(action.getId(), null, Description.required("New description"), null))
                .isInstanceOf(InvalidEntityStateTransitionException.class)
                .hasMessageContaining("active rework request");
        assertThatThrownBy(() -> change.updateAction(action.getId(), null, null, RollbackPlan.required("New rollback")))
                .isInstanceOf(InvalidEntityStateTransitionException.class)
                .hasMessageContaining("active rework request");
    }

    @Test
    void given_rework_request_when_action_is_modified_then_all_non_rejected_reviewers_re_review_only_that_action() {
        Action reworkedAction = action("Reworked action");
        Action isolatedAction = action("Isolated action");
        Change change = teamReviewChangeWith(reworkedAction, isolatedAction);
        change.assignTeamLeadsToAction(reworkedAction.getId(), TEAM_LEAD_ID);
        change.assignTeamLeadsToAction(reworkedAction.getId(), OTHER_TEAM_LEAD_ID);
        change.recordTeamLeadDecisionOnAction(
                reworkedAction.getId(), TEAM_LEAD_ID, ReviewDecision.REQUEST_REWORK, "Clarify rollback");
        change.recordTeamLeadDecisionOnAction(
                reworkedAction.getId(), OTHER_TEAM_LEAD_ID, ReviewDecision.APPROVED, "Approved original");
        UUID firstAssignmentId = reworkedAction.getTeamLeadAssignments().getFirst().getId();
        UUID secondAssignmentId = reworkedAction.getTeamLeadAssignments().get(1).getId();
        change.clearDomainEvents();

        change.updateAction(
                reworkedAction.getId(), null, null,
                RollbackPlan.required("Clarified rollback procedure"));

        assertThat(reworkedAction.getStatus()).isEqualTo(ActionStatus.IN_REVIEW);
        assertThat(reworkedAction.getPendingReviewCount()).isEqualTo(2);
        assertThat(reworkedAction.getApprovedCount()).isZero();
        assertThat(reworkedAction.getReworkRequestedCount()).isZero();
        assertThat(reworkedAction.getTeamLeadAssignments()).hasSize(4);
        assertThat(reworkedAction.getTeamLeadAssignments().subList(2, 4))
                .allSatisfy(assignment -> {
                    assertThat(assignment.isPending()).isTrue();
                })
                .extracting(assignment -> assignment.getPreviousAssignmentId().value())
                .containsExactly(firstAssignmentId, secondAssignmentId);
        assertThat(isolatedAction.getStatus()).isEqualTo(ActionStatus.DRAFT);
        assertThat(isolatedAction.getTeamLeadAssignments()).isEmpty();
        assertThat(change.pullDomainEvents())
                .singleElement()
                .isInstanceOfSatisfying(ActionReviewReopenedEvent.class, event -> {
                    assertThat(event.getActionId()).isEqualTo(reworkedAction.getId());
                    assertThat(event.getActionKey()).isEqualTo(reworkedAction.getKey());
                    assertThat(event.getPendingTeamLeadIds())
                            .containsExactlyInAnyOrder(TEAM_LEAD_ID, OTHER_TEAM_LEAD_ID);
                });

        change.remindPendingTeamLeads();

        assertThat(change.pullDomainEvents())
                .singleElement()
                .isInstanceOfSatisfying(PendingTeamLeadsReminderRequestedEvent.class, event -> {
                    assertThat(event.getPendingAssignments())
                            .extracting(PendingTeamLeadsReminderRequestedEvent.PendingAssignment::teamLeadId)
                            .containsExactlyInAnyOrder(TEAM_LEAD_ID, OTHER_TEAM_LEAD_ID);
                    assertThat(event.getPendingAssignments())
                            .extracting(PendingTeamLeadsReminderRequestedEvent.PendingAssignment::actionKey)
                            .containsOnly(reworkedAction.getKey());
                });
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
        change.assignTeamLeadsToAction(action.getId(), TEAM_LEAD_ID);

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
        change.assignTeamLeadsToAction(action.getId(), TEAM_LEAD_ID);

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
        change.assignTeamLeadsToAction(action.getId(), TEAM_LEAD_ID);
        change.recordTeamLeadDecisionOnAction(action.getId(), TEAM_LEAD_ID, ReviewDecision.APPROVED, "Ready");
        change.clearDomainEvents();

        change.submitToOutsourcingManager();

        assertThat(change.getStatus()).isEqualTo(ChangeStatus.OUTSOURCING_REVIEW);
        assertThat(change.pullDomainEvents()).singleElement().isInstanceOf(ChangeSubmittedToReviewEvent.class);
    }

    @Test
    void given_outsourcing_review_change_when_outsourcing_approves_then_change_awaits_scheduling() {
        Change change = outsourcingReviewChangeWithApprovedAction();
        change.clearDomainEvents();

        change.recordOutsourcingManagerDecision(ReviewDecision.APPROVED, "Approved");

        assertThat(change.getStatus()).isEqualTo(ChangeStatus.AWAITING_SCHEDULING);
        assertThat(change.getActions()).allSatisfy(action ->
                assertThat(action.getStatus()).isEqualTo(ActionStatus.READY_FOR_EXECUTION));
        assertThat(change.pullDomainEvents())
                .extracting(Object::getClass)
                .containsExactly(
                        OutsourcingManagerDecisionRecordedEvent.class,
                        ChangeApprovedForSchedulingEvent.class);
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
    void given_outsourcing_review_change_when_outsourcing_requests_rework_then_change_returns_to_team_review_and_approvals_are_preserved() {
        Change change = outsourcingReviewChangeWithApprovedAction();

        change.recordOutsourcingManagerDecision(ReviewDecision.REQUEST_REWORK, "Rework");

        assertThat(change.getStatus()).isEqualTo(ChangeStatus.TEAM_REVIEW);
        assertThat(change.getActions()).allSatisfy(action ->
                assertThat(action.getStatus()).isEqualTo(ActionStatus.READY_FOR_EXECUTION));
        assertThat(change.getActions().getFirst().getApprovedCount()).isEqualTo(1);
    }

    @Test
    void given_outsourcing_rework_when_one_action_is_edited_then_only_its_reviewers_review_again() {
        Action editedAction = action("Edit this action");
        Action unchangedAction = action("Keep this action");
        Change change = teamReviewChangeWith(editedAction, unchangedAction);
        change.assignTeamLeadsToAction(editedAction.getId(), TEAM_LEAD_ID);
        change.assignTeamLeadsToAction(unchangedAction.getId(), OTHER_TEAM_LEAD_ID);
        change.recordTeamLeadDecisionOnAction(
                editedAction.getId(), TEAM_LEAD_ID, ReviewDecision.APPROVED, "Ready");
        change.recordTeamLeadDecisionOnAction(
                unchangedAction.getId(), OTHER_TEAM_LEAD_ID, ReviewDecision.APPROVED, "Ready");
        change.submitToOutsourcingManager();
        change.recordOutsourcingManagerDecision(ReviewDecision.REQUEST_REWORK, "Update one action");
        UUID originalAssignmentId = editedAction.getTeamLeadAssignments().getFirst().getId();
        change.clearDomainEvents();

        change.updateAction(
                editedAction.getId(), null,
                Description.required("Description requested by outsourcing"), null);
        assertThat(change.getStatus()).isEqualTo(ChangeStatus.TEAM_REVIEW);
        assertThat(editedAction.getStatus()).isEqualTo(ActionStatus.IN_REVIEW);
        assertThat(editedAction.getTeamLeadAssignments()).hasSize(2);
        assertThatThrownBy(change::submitToOutsourcingManager)
                .isInstanceOf(InvalidEntityStateTransitionException.class)
                .hasMessageContaining("READY_FOR_EXECUTION");
        assertThat(editedAction.getTeamLeadAssignments().getLast()).satisfies(assignment -> {
            assertThat(assignment.isPending()).isTrue();
            assertThat(assignment.getTeamLeadId()).isEqualTo(TEAM_LEAD_ID);
            assertThat(assignment.getPreviousAssignmentId().value()).isEqualTo(originalAssignmentId);
        });
        assertThat(unchangedAction.getStatus()).isEqualTo(ActionStatus.READY_FOR_EXECUTION);
        assertThat(unchangedAction.getTeamLeadAssignments()).hasSize(1);
        assertThat(change.pullDomainEvents())
                .singleElement()
                .isInstanceOfSatisfying(ActionReviewReopenedEvent.class, event -> {
                    assertThat(event.getActionId()).isEqualTo(editedAction.getId());
                    assertThat(event.getPendingTeamLeadIds()).containsExactly(TEAM_LEAD_ID);
                });

        change.recordTeamLeadDecisionOnAction(
                editedAction.getId(), TEAM_LEAD_ID, ReviewDecision.APPROVED, "Rework approved");
        change.submitToOutsourcingManager();

        assertThat(change.getStatus()).isEqualTo(ChangeStatus.OUTSOURCING_REVIEW);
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
        assertThat(change.pullDomainEvents())
                .anyMatch(ActionCompletedEvent.class::isInstance);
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
    void given_team_review_change_when_cancelled_then_change_and_actions_are_cancelled() {
        Action action = action("Review action");
        Change change = teamReviewChangeWith(action);

        change.cancel(CHANGE_LEAD_ID);

        assertThat(change.getStatus()).isEqualTo(ChangeStatus.CANCELLED);
        assertThat(action.getStatus()).isEqualTo(ActionStatus.CANCELLED);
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
    void given_cancelled_change_when_restored_then_business_lifecycle_is_preserved() {
        Action action = action("Restore action");
        Change change = draftChange();
        change.addActions(action);
        change.cancel(CHANGE_LEAD_ID);
        change.clearDomainEvents();

        change.restore(CHANGE_LEAD_ID);

        assertThat(change.getStatus()).isEqualTo(ChangeStatus.CANCELLED);
        assertThat(action.getStatus()).isEqualTo(ActionStatus.CANCELLED);
        assertThat(change.pullDomainEvents()).singleElement().isInstanceOf(ChangeRestoredEvent.class);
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

        change.removeAttachments(attachment.getId());

        assertThat(change.getAttachments()).isEmpty();
        assertThat(change.pullDomainEvents()).singleElement().isInstanceOf(AttachmentRemovedEvent.class);
    }

    @Test
    void given_multiple_attachments_when_removed_in_bulk_then_all_attachments_are_removed_and_events_raised() {
        Attachment attachment1 = Attachment.create(
                AttachmentName.of("file-1"),
                AttachmentExtension.of("pdf"),
                "changes/file-1.pdf"
        );
        Attachment attachment2 = Attachment.create(
                AttachmentName.of("file-2"),
                AttachmentExtension.of("png"),
                "changes/file-2.png"
        );
        Change change = draftChange();
        change.addAttachments(attachment1, attachment2);
        change.clearDomainEvents();

        change.removeAttachments(attachment1.getId(), attachment2.getId());

        assertThat(change.getAttachments()).isEmpty();
        assertThat(change.pullDomainEvents()).hasSize(2)
                .allMatch(event -> event instanceof AttachmentRemovedEvent);
    }

    @Test
    void given_team_review_change_when_attachment_is_added_then_attachment_is_part_of_aggregate() {
        Change change = teamReviewChangeWith(action("Reviewed action"));
        Attachment attachment = Attachment.create(
                AttachmentName.of("late-file"),
                AttachmentExtension.of("pdf"),
                "changes/late-file.pdf"
        );

        change.clearDomainEvents();

        change.addAttachments(attachment);

        assertThat(change.getAttachments()).containsExactly(attachment);
        assertThat(change.pullDomainEvents()).singleElement().isInstanceOf(AttachmentAddedEvent.class);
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
    void given_pending_assignments_when_reminder_is_requested_then_event_contains_pending_pairs() {
        Action action = action("Notify action");
        Change change = teamReviewChangeWith(action);
        change.assignTeamLeadsToAction(action.getId(), TEAM_LEAD_ID);
        change.clearDomainEvents();

        change.remindPendingTeamLeads();

        assertThat(change.pullDomainEvents())
                .singleElement()
                .isInstanceOfSatisfying(PendingTeamLeadsReminderRequestedEvent.class, event ->
                        assertThat(event.getPendingAssignments())
                                .singleElement()
                                .satisfies(pending -> {
                                    assertThat(pending.actionId()).isEqualTo(action.getId());
                                    assertThat(pending.teamLeadId()).isEqualTo(TEAM_LEAD_ID);
                                }));
    }

    @Test
    void given_no_pending_assignments_when_reminder_is_requested_then_operation_is_rejected() {
        Change change = teamReviewChangeWith(action("No pending assignment"));

        assertThatThrownBy(change::remindPendingTeamLeads)
                .isInstanceOf(InvalidEntityStateTransitionException.class)
                .hasMessageContaining("no pending Team Lead assignments");
    }

    @Test
    void given_team_review_action_awaiting_assignment_when_content_is_updated_then_action_fields_change() {
        Action action = action("Original action");
        Change change = teamReviewChangeWith(action);

        change.updateAction(
                action.getId(),
                Title.of("Updated action"),
                Description.required("Updated description"),
                RollbackPlan.required("Updated rollback"));

        assertThat(action.getTitle()).isEqualTo(Title.of("Updated action"));
        assertThat(action.getDescription()).isEqualTo(Description.required("Updated description"));
        assertThat(action.getRollbackPlan()).isEqualTo(RollbackPlan.required("Updated rollback"));
    }

    @Test
    void given_team_review_change_when_team_leads_are_assigned_in_bulk_then_action_becomes_in_review_and_events_are_raised() {
        Action action = action("Bulk assign action");
        Change change = teamReviewChangeWith(action);
        change.clearDomainEvents();

        change.assignTeamLeadsToAction(action.getId(), TEAM_LEAD_ID, OTHER_TEAM_LEAD_ID);

        assertThat(action.getStatus()).isEqualTo(ActionStatus.IN_REVIEW);
        assertThat(action.getTeamLeadAssignments()).hasSize(2);
        assertThat(action.getPendingReviewCount()).isEqualTo(2);

        List<IDomainEvent> events = change.pullDomainEvents();
        assertThat(events).hasSize(2);
        assertThat(events)
                .allMatch(TeamLeadAssignedToActionEvent.class::isInstance)
                .extracting(e -> ((TeamLeadAssignedToActionEvent) e).getTeamLeadId())
                .containsExactly(TEAM_LEAD_ID, OTHER_TEAM_LEAD_ID);
    }

    @Test
    void given_team_review_change_with_pending_assignment_when_unassigned_then_action_becomes_pending_assignment() {
        Action action = action("Unassign action");
        Change change = teamReviewChangeWith(action);
        change.assignTeamLeadsToAction(action.getId(), TEAM_LEAD_ID);
        change.clearDomainEvents();

        change.unassignTeamLeadsFromAction(action.getId(), TEAM_LEAD_ID);

        assertThat(action.getStatus()).isEqualTo(ActionStatus.PENDING_ASSIGNMENT);
        assertThat(action.getTeamLeadAssignments()).isEmpty();

        List<IDomainEvent> events = change.pullDomainEvents();
        assertThat(events).singleElement().isInstanceOfSatisfying(TeamLeadsUnassignedFromActionEvent.class, event -> {
            assertThat(event.getAggregateRootId()).isEqualTo(change.getId());
            assertThat(event.getChangeKey()).isEqualTo(change.getKey());
            assertThat(event.getActionId()).isEqualTo(action.getId());
            assertThat(event.getActionKey()).isEqualTo(action.getKey());
            assertThat(event.getUnassignedTeamLeadIds()).containsExactly(TEAM_LEAD_ID);
        });
    }

    @Test
    void given_action_with_approved_and_pending_lead_when_pending_lead_unassigned_then_action_becomes_ready_for_execution() {
        Action action = action("Partial approval action");
        Change change = teamReviewChangeWith(action);
        change.assignTeamLeadsToAction(action.getId(), TEAM_LEAD_ID);
        change.assignTeamLeadsToAction(action.getId(), OTHER_TEAM_LEAD_ID);

        change.recordTeamLeadDecisionOnAction(
                action.getId(), TEAM_LEAD_ID, ReviewDecision.APPROVED, "Approved by first lead");
        assertThat(action.getStatus()).isEqualTo(ActionStatus.IN_REVIEW);

        change.unassignTeamLeadsFromAction(action.getId(), OTHER_TEAM_LEAD_ID);

        assertThat(action.getStatus()).isEqualTo(ActionStatus.READY_FOR_EXECUTION);
        assertThat(action.getApprovedCount()).isEqualTo(1);
        assertThat(action.getPendingReviewCount()).isZero();
    }

    @Test
    void given_action_in_ready_for_execution_when_unassign_attempted_then_invalid_state_transition_is_thrown() {
        Action action = action("Approved lead action");
        Change change = teamReviewChangeWith(action);
        change.assignTeamLeadsToAction(action.getId(), TEAM_LEAD_ID);
        change.recordTeamLeadDecisionOnAction(
                action.getId(), TEAM_LEAD_ID, ReviewDecision.APPROVED, "Approved");

        assertThatThrownBy(() -> change.unassignTeamLeadsFromAction(action.getId(), TEAM_LEAD_ID))
                .isInstanceOf(InvalidEntityStateTransitionException.class)
                .hasMessageContaining("READY_FOR_EXECUTION");
    }

    @Test
    void given_action_in_review_when_unassign_attempted_on_already_approved_lead_then_invalid_assignment_state_is_thrown() {
        Action action = action("Mixed status action");
        Change change = teamReviewChangeWith(action);
        change.assignTeamLeadsToAction(action.getId(), TEAM_LEAD_ID);
        change.assignTeamLeadsToAction(action.getId(), OTHER_TEAM_LEAD_ID);
        change.recordTeamLeadDecisionOnAction(
                action.getId(), TEAM_LEAD_ID, ReviewDecision.APPROVED, "Approved");

        assertThatThrownBy(() -> change.unassignTeamLeadsFromAction(action.getId(), TEAM_LEAD_ID))
                .isInstanceOf(InvalidAssignmentStateException.class)
                .hasMessageContaining("no pending assignment found");
    }

    @Test
    void given_team_review_change_when_multiple_pending_leads_unassigned_in_bulk_then_all_are_removed() {
        Action action = action("Bulk unassign action");
        Change change = teamReviewChangeWith(action);
        change.assignTeamLeadsToAction(action.getId(), TEAM_LEAD_ID, OTHER_TEAM_LEAD_ID);
        change.clearDomainEvents();

        change.unassignTeamLeadsFromAction(action.getId(), TEAM_LEAD_ID, OTHER_TEAM_LEAD_ID);

        assertThat(action.getStatus()).isEqualTo(ActionStatus.PENDING_ASSIGNMENT);
        assertThat(action.getTeamLeadAssignments()).isEmpty();

        List<IDomainEvent> events = change.pullDomainEvents();
        assertThat(events).singleElement().isInstanceOfSatisfying(TeamLeadsUnassignedFromActionEvent.class, event -> {
            assertThat(event.getActionKey()).isEqualTo(action.getKey());
            assertThat(event.getUnassignedTeamLeadIds()).containsExactly(TEAM_LEAD_ID, OTHER_TEAM_LEAD_ID);
        });
    }
}
