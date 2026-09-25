package org.dxc.changeservice.change.features.commands.remind_pending_team_leads.adapter.out.messaging.producer;

import org.dxc.changeservice.change.domain.events.PendingTeamLeadsReminderRequestedEvent;
import org.dxc.changeservice.change.domain.valueobjects.CampusId;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.ACTION_ID;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.ACTION_KEY;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.CHANGE_ID;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.CHANGE_KEY;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.OCCURRED_ON;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.TEAM_LEAD_ID;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.TITLE;

@DisplayName("PendingTeamLeadsReminderRequestedIntegrationEvent outbound adapter")
class PendingTeamLeadsReminderRequestedIntegrationEventTest {

    @Test
    void given_reminder_requested_domain_event_when_mapped_then_public_integration_contract_is_preserved() {
        PendingTeamLeadsReminderRequestedEvent domainEvent = new PendingTeamLeadsReminderRequestedEvent(
                CHANGE_ID,
                CHANGE_KEY,
                TITLE,
                CampusId.of("campus-1"),
                CampusId.of("owner-campus-1"),
                List.of(new PendingTeamLeadsReminderRequestedEvent.PendingAssignment(
                        ACTION_ID, ACTION_KEY, TITLE, TEAM_LEAD_ID)),
                OCCURRED_ON);

        PendingTeamLeadsReminderRequestedIntegrationEvent event =
                new PendingTeamLeadsReminderRequestedIntegrationEventMapper().map(domainEvent);

        assertThat(event.eventId()).isEqualTo(domainEvent.getEventId());
        assertThat(event.changeId()).isEqualTo(CHANGE_ID);
        assertThat(event.changeKey()).isEqualTo(CHANGE_KEY.value());
        assertThat(event.changeTitle()).isEqualTo(TITLE.value());
        assertThat(event.clientCampusId()).isEqualTo("campus-1");
        assertThat(event.ownerCampusId()).isEqualTo("owner-campus-1");
        assertThat(event.pendingAssignments()).singleElement()
                .satisfies(item -> {
                    assertThat(item.actionId()).isEqualTo(ACTION_ID);
                    assertThat(item.actionKey()).isEqualTo(ACTION_KEY.value());
                    assertThat(item.actionTitle()).isEqualTo(TITLE.value());
                    assertThat(item.teamLeadId()).isEqualTo(TEAM_LEAD_ID.value());
                });
        assertThat(event.occurredOn()).isEqualTo(OCCURRED_ON);
    }

    @Test
    void given_integration_event_type_when_checked_then_outbox_annotation_targets_matching_domain_event() {
        PublishToOutbox annotation = PendingTeamLeadsReminderRequestedIntegrationEvent.class.getAnnotation(PublishToOutbox.class);

        assertThat(annotation).isNotNull();
        assertThat(annotation.domainEvent()).isEqualTo(PendingTeamLeadsReminderRequestedEvent.class);
        assertThat(annotation.eventType()).isEqualTo("PENDING_TEAM_LEADS_REMINDER_REQUESTED");
    }
}
