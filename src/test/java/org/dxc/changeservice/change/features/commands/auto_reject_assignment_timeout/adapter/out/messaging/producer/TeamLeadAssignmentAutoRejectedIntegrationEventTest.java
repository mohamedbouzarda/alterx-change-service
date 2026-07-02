package org.dxc.changeservice.change.features.commands.auto_reject_assignment_timeout.adapter.out.messaging.producer;

import org.dxc.changeservice.change.domain.events.TeamLeadAssignmentAutoRejectedEvent;
import org.dxc.changeservice.change.domain.valueobjects.ChangeClientCampusId;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.ACTION_ID;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.CHANGE_ID;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.CHANGE_KEY;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.CHANGE_LEAD_ID;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.OCCURRED_ON;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.TEAM_LEAD_ID;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.TITLE;

@DisplayName("TeamLeadAssignmentAutoRejectedIntegrationEvent outbound adapter")
class TeamLeadAssignmentAutoRejectedIntegrationEventTest {

    @Test
    void given_auto_rejected_assignment_domain_event_when_mapped_then_public_integration_contract_is_preserved() {
        TeamLeadAssignmentAutoRejectedEvent domainEvent = new TeamLeadAssignmentAutoRejectedEvent(
                CHANGE_ID,
                CHANGE_KEY,
                TITLE,
                ChangeClientCampusId.of("campus-1"),
                CHANGE_LEAD_ID,
                ACTION_ID,
                TITLE,
                TEAM_LEAD_ID,
                "Auto-rejected: 48-hour review timeout exceeded.",
                OCCURRED_ON);

        TeamLeadAssignmentAutoRejectedIntegrationEvent event =
                TeamLeadAssignmentAutoRejectedIntegrationEvent.fromDomainEvent(domainEvent);

        assertThat(event.eventId()).isEqualTo(domainEvent.getEventId());
        assertThat(event.changeId()).isEqualTo(CHANGE_ID);
        assertThat(event.changeKey()).isEqualTo(CHANGE_KEY.value());
        assertThat(event.changeTitle()).isEqualTo(TITLE.value());
        assertThat(event.changeClientCampusId()).isEqualTo("campus-1");
        assertThat(event.changeLeadId()).isEqualTo(CHANGE_LEAD_ID.value());
        assertThat(event.actionId()).isEqualTo(ACTION_ID);
        assertThat(event.actionTitle()).isEqualTo(TITLE.value());
        assertThat(event.teamLeadId()).isEqualTo(TEAM_LEAD_ID.value());
        assertThat(event.reason()).isEqualTo("Auto-rejected: 48-hour review timeout exceeded.");
        assertThat(event.occurredOn()).isEqualTo(OCCURRED_ON);
    }

    @Test
    void given_integration_event_type_when_checked_then_outbox_annotation_targets_matching_domain_event() {
        PublishToOutbox annotation =
                TeamLeadAssignmentAutoRejectedIntegrationEvent.class.getAnnotation(PublishToOutbox.class);

        assertThat(annotation).isNotNull();
        assertThat(annotation.domainEvent()).isEqualTo(TeamLeadAssignmentAutoRejectedEvent.class);
        assertThat(annotation.eventType()).isEqualTo("TEAM_LEAD_ASSIGNMENT_AUTO_REJECTED");
    }
}
