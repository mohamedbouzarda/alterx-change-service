package org.dxc.changeservice.change.features.commands.assign_team_lead.adapter.out.messaging.producer;

import org.dxc.changeservice.change.domain.events.TeamLeadAssignedToActionEvent;
import org.dxc.changeservice.change.domain.enums.TeamLeadAssignmentReason;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.ACTION_ID;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.CHANGE_ID;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.CHANGE_KEY;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.OCCURRED_ON;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.TEAM_LEAD_ID;

@DisplayName("TeamLeadAssignedToActionIntegrationEvent outbound adapter")
class TeamLeadAssignedToActionIntegrationEventTest {

    @Test
    void given_team_lead_assigned_domain_event_when_mapped_then_public_integration_contract_is_preserved() {
        UUID assignmentId = UUID.randomUUID();
        TeamLeadAssignedToActionEvent domainEvent = new TeamLeadAssignedToActionEvent(
                CHANGE_ID, CHANGE_KEY, ACTION_ID, assignmentId, null,
                TEAM_LEAD_ID, TeamLeadAssignmentReason.INITIAL_ASSIGNMENT, OCCURRED_ON);

        TeamLeadAssignedToActionIntegrationEvent event = TeamLeadAssignedToActionIntegrationEvent.fromDomainEvent(domainEvent);

        assertThat(event.eventId()).isEqualTo(domainEvent.getEventId());
        assertThat(event.changeId()).isEqualTo(CHANGE_ID);
        assertThat(event.changeKey()).isEqualTo(CHANGE_KEY.value());
        assertThat(event.actionId()).isEqualTo(ACTION_ID);
        assertThat(event.assignmentId()).isEqualTo(assignmentId);
        assertThat(event.previousAssignmentId()).isNull();
        assertThat(event.teamLeadId()).isEqualTo(TEAM_LEAD_ID.value());
        assertThat(event.assignmentReason()).isEqualTo("INITIAL_ASSIGNMENT");
        assertThat(event.occurredOn()).isEqualTo(OCCURRED_ON);
    }

    @Test
    void given_integration_event_type_when_checked_then_outbox_annotation_targets_matching_domain_event() {
        PublishToOutbox annotation = TeamLeadAssignedToActionIntegrationEvent.class.getAnnotation(PublishToOutbox.class);

        assertThat(annotation).isNotNull();
        assertThat(annotation.domainEvent()).isEqualTo(TeamLeadAssignedToActionEvent.class);
    }
}
