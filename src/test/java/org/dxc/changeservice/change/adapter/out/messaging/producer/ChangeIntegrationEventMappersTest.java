package org.dxc.changeservice.change.adapter.out.messaging.producer;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.change.domain.events.ActionCompletedEvent;
import org.dxc.changeservice.change.domain.events.ChangeApprovedForSchedulingEvent;
import org.dxc.changeservice.change.domain.events.ChangeCancelledEvent;
import org.dxc.changeservice.change.domain.events.ChangeCompletedEvent;
import org.dxc.changeservice.change.domain.events.ChangeScheduledEvent;
import org.dxc.changeservice.change.domain.events.ChangeStartedEvent;
import org.dxc.changeservice.change.domain.events.ChangeSubmittedToReviewEvent;
import org.dxc.changeservice.change.domain.events.OutsourcingManagerDecisionRecordedEvent;
import org.dxc.changeservice.change.domain.events.PendingTeamLeadsReminderRequestedEvent;
import org.dxc.changeservice.change.domain.events.TeamLeadAssignmentAutoRejectedEvent;
import org.dxc.changeservice.change.domain.events.TeamLeadDecisionRecordedEvent;
import org.dxc.changeservice.change.domain.valueobjects.CampusId;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Title;
import org.dxc.changeservice.change.features.commands.auto_reject_assignment_timeout.adapter.out.messaging.producer.TeamLeadAssignmentAutoRejectedIntegrationEvent;
import org.dxc.changeservice.change.features.commands.auto_reject_assignment_timeout.adapter.out.messaging.producer.TeamLeadAssignmentAutoRejectedIntegrationEventMapper;
import org.dxc.changeservice.change.features.commands.cancel_change.adapter.out.messaging.producer.ChangeCancelledIntegrationEvent;
import org.dxc.changeservice.change.features.commands.cancel_change.adapter.out.messaging.producer.ChangeCancelledIntegrationEventMapper;
import org.dxc.changeservice.change.features.commands.complete_change.adapter.out.messaging.producer.ChangeCompletedIntegrationEvent;
import org.dxc.changeservice.change.features.commands.complete_change.adapter.out.messaging.producer.ChangeCompletedIntegrationEventMapper;
import org.dxc.changeservice.change.features.commands.mark_action_as_done.adapter.out.messaging.producer.ActionCompletedIntegrationEvent;
import org.dxc.changeservice.change.features.commands.mark_action_as_done.adapter.out.messaging.producer.ActionCompletedIntegrationEventMapper;
import org.dxc.changeservice.change.features.commands.mark_change_as_scheduled.adapter.out.messaging.producer.ChangeScheduledIntegrationEvent;
import org.dxc.changeservice.change.features.commands.mark_change_as_scheduled.adapter.out.messaging.producer.ChangeScheduledIntegrationEventMapper;
import org.dxc.changeservice.change.features.commands.record_outsourcing_manager_decision.adapter.out.messaging.producer.ChangeApprovedForSchedulingIntegrationEvent;
import org.dxc.changeservice.change.features.commands.record_outsourcing_manager_decision.adapter.out.messaging.producer.ChangeApprovedForSchedulingIntegrationEventMapper;
import org.dxc.changeservice.change.features.commands.record_outsourcing_manager_decision.adapter.out.messaging.producer.OutsourcingManagerDecisionRecordedIntegrationEvent;
import org.dxc.changeservice.change.features.commands.record_outsourcing_manager_decision.adapter.out.messaging.producer.OutsourcingManagerDecisionRecordedIntegrationEventMapper;
import org.dxc.changeservice.change.features.commands.record_team_lead_decision.adapter.out.messaging.producer.TeamLeadDecisionRecordedIntegrationEvent;
import org.dxc.changeservice.change.features.commands.record_team_lead_decision.adapter.out.messaging.producer.TeamLeadDecisionRecordedIntegrationEventMapper;
import org.dxc.changeservice.change.features.commands.remind_pending_team_leads.adapter.out.messaging.producer.PendingTeamLeadsReminderRequestedIntegrationEvent;
import org.dxc.changeservice.change.features.commands.remind_pending_team_leads.adapter.out.messaging.producer.PendingTeamLeadsReminderRequestedIntegrationEventMapper;
import org.dxc.changeservice.change.features.commands.start_change_execution.adapter.out.messaging.producer.ChangeStartedIntegrationEvent;
import org.dxc.changeservice.change.features.commands.start_change_execution.adapter.out.messaging.producer.ChangeStartedIntegrationEventMapper;
import org.dxc.changeservice.change.features.commands.submit_to_outsourcing_manager.adapter.out.messaging.producer.ChangeSubmittedToReviewIntegrationEvent;
import org.dxc.changeservice.change.features.commands.submit_to_outsourcing_manager.adapter.out.messaging.producer.ChangeSubmittedToReviewIntegrationEventMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Change integration event mappers")
class ChangeIntegrationEventMappersTest {

    private final Instant now = Instant.parse("2026-05-25T10:00:00Z");
    private final UUID changeId = UUID.randomUUID();
    private final UUID actionId = UUID.randomUUID();
    private final UUID assignmentId = UUID.randomUUID();
    private final ChangeKey changeKey = ChangeKey.of("CHG-202605-0001");
    private final Title title = Title.of("Upgrade DB");
    private final Title actionTitle = Title.of("Backup database");
    private final CampusId clientCampusId = CampusId.of("campus-1");
    private final CampusId ownerCampusId = CampusId.of("owner-1");
    private final ChangeLeadId changeLeadId = ChangeLeadId.of("lead-1");
    private final TeamLeadId teamLeadId = TeamLeadId.of("tl-1");

    @Test
    void given_change_submitted_event_when_mapped_then_integration_event_is_produced() {
        ChangeSubmittedToReviewEvent event = new ChangeSubmittedToReviewEvent(
                changeId, changeKey, title, changeLeadId, RiskLevel.HIGH, 12, now);

        ChangeSubmittedToReviewIntegrationEvent integration =
                new ChangeSubmittedToReviewIntegrationEventMapper().map(event);

        assertThat(integration.changeId()).isEqualTo(changeId);
        assertThat(integration.eventId()).isEqualTo(event.getEventId());
        assertThat(integration.occurredOn()).isEqualTo(now);
    }

    @Test
    void given_action_completed_event_when_mapped_then_integration_event_is_produced() {
        ActionCompletedEvent event = new ActionCompletedEvent(
                changeId, changeKey, title, clientCampusId, ownerCampusId, changeLeadId,
                actionId, actionTitle, List.of(teamLeadId), now);

        ActionCompletedIntegrationEvent integration =
                new ActionCompletedIntegrationEventMapper().map(event);

        assertThat(integration.changeId()).isEqualTo(changeId);
        assertThat(integration.actionId()).isEqualTo(actionId);
        assertThat(integration.teamLeadIds()).containsExactly("tl-1");
    }

    @Test
    void given_change_approved_for_scheduling_event_when_mapped_then_integration_event_is_produced() {
        ChangeApprovedForSchedulingEvent event = new ChangeApprovedForSchedulingEvent(
                changeId, now);

        ChangeApprovedForSchedulingIntegrationEvent integration =
                new ChangeApprovedForSchedulingIntegrationEventMapper().map(event);

        assertThat(integration.changeId()).isEqualTo(changeId);
        assertThat(integration.occurredOn()).isEqualTo(now);
    }

    @Test
    void given_change_cancelled_event_when_mapped_then_integration_event_is_produced() {
        ChangeCancelledEvent event = new ChangeCancelledEvent(
                changeId, changeKey, clientCampusId, ownerCampusId, title, changeLeadId,
                List.of(teamLeadId), now);

        ChangeCancelledIntegrationEvent integration =
                new ChangeCancelledIntegrationEventMapper().map(event);

        assertThat(integration.changeId()).isEqualTo(changeId);
        assertThat(integration.changeKey()).isEqualTo("CHG-202605-0001");
    }

    @Test
    void given_change_completed_event_when_mapped_then_integration_event_is_produced() {
        ChangeCompletedEvent event = new ChangeCompletedEvent(
                changeId, changeKey, title, clientCampusId, ownerCampusId, changeLeadId,
                List.of(teamLeadId), now);

        ChangeCompletedIntegrationEvent integration =
                new ChangeCompletedIntegrationEventMapper().map(event);

        assertThat(integration.changeId()).isEqualTo(changeId);
        assertThat(integration.clientCampusId()).isEqualTo("campus-1");
    }

    @Test
    void given_change_scheduled_event_when_mapped_then_integration_event_is_produced() {
        ChangeScheduledEvent event = new ChangeScheduledEvent(
                changeId, changeKey, title, clientCampusId, ownerCampusId, changeLeadId, "SCHED-1", now);

        ChangeScheduledIntegrationEvent integration =
                new ChangeScheduledIntegrationEventMapper().map(event);

        assertThat(integration.changeId()).isEqualTo(changeId);
        assertThat(integration.externalScheduleId()).isEqualTo("SCHED-1");
    }

    @Test
    void given_change_started_event_when_mapped_then_integration_event_is_produced() {
        ChangeStartedEvent event = new ChangeStartedEvent(
                changeId, changeKey, title, clientCampusId, ownerCampusId, changeLeadId, List.of(teamLeadId), now);

        ChangeStartedIntegrationEvent integration =
                new ChangeStartedIntegrationEventMapper().map(event);

        assertThat(integration.changeId()).isEqualTo(changeId);
    }

    @Test
    void given_outsourcing_decision_event_when_mapped_then_integration_event_is_produced() {
        OutsourcingManagerDecisionRecordedEvent event = new OutsourcingManagerDecisionRecordedEvent(
                changeId, changeKey, title, clientCampusId, ownerCampusId, changeLeadId,
                ReviewDecision.APPROVED, "Approved by OSM", now);

        OutsourcingManagerDecisionRecordedIntegrationEvent integration =
                new OutsourcingManagerDecisionRecordedIntegrationEventMapper().map(event);

        assertThat(integration.changeId()).isEqualTo(changeId);
        assertThat(integration.decision()).isEqualTo("APPROVED");
    }

    @Test
    void given_team_lead_decision_event_when_mapped_then_integration_event_is_produced() {
        TeamLeadDecisionRecordedEvent event = new TeamLeadDecisionRecordedEvent(
                changeId, changeKey, title, clientCampusId, ownerCampusId, changeLeadId,
                actionId, actionTitle, assignmentId, ActionStatus.READY_FOR_EXECUTION,
                teamLeadId, ReviewDecision.APPROVED, "Approved by TL", now);

        TeamLeadDecisionRecordedIntegrationEvent integration =
                new TeamLeadDecisionRecordedIntegrationEventMapper().map(event);

        assertThat(integration.changeId()).isEqualTo(changeId);
        assertThat(integration.actionId()).isEqualTo(actionId);
        assertThat(integration.decision()).isEqualTo("APPROVED");
    }

    @Test
    void given_auto_rejected_event_when_mapped_then_integration_event_is_produced() {
        TeamLeadAssignmentAutoRejectedEvent event = new TeamLeadAssignmentAutoRejectedEvent(
                changeId, changeKey, title, clientCampusId, ownerCampusId, changeLeadId,
                actionId, actionTitle, teamLeadId, "48h timeout", now);

        TeamLeadAssignmentAutoRejectedIntegrationEvent integration =
                new TeamLeadAssignmentAutoRejectedIntegrationEventMapper().map(event);

        assertThat(integration.changeId()).isEqualTo(changeId);
        assertThat(integration.actionId()).isEqualTo(actionId);
        assertThat(integration.teamLeadId()).isEqualTo("tl-1");
    }

    @Test
    void given_reminder_requested_event_when_mapped_then_integration_event_is_produced() {
        PendingTeamLeadsReminderRequestedEvent event = new PendingTeamLeadsReminderRequestedEvent(
                changeId, changeKey, title, clientCampusId, ownerCampusId,
                List.of(new PendingTeamLeadsReminderRequestedEvent.PendingAssignment(actionId, actionTitle, teamLeadId)),
                now);

        PendingTeamLeadsReminderRequestedIntegrationEvent integration =
                new PendingTeamLeadsReminderRequestedIntegrationEventMapper().map(event);

        assertThat(integration.changeId()).isEqualTo(changeId);
        assertThat(integration.pendingAssignments()).hasSize(1);
    }
}
