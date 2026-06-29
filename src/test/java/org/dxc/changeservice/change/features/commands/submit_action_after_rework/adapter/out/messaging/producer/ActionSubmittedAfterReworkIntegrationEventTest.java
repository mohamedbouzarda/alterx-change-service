package org.dxc.changeservice.change.features.commands.submit_action_after_rework.adapter.out.messaging.producer;

import org.dxc.changeservice.change.domain.events.ActionSubmittedAfterReworkEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.ACTION_ID;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.CHANGE_ID;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.CHANGE_KEY;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.OCCURRED_ON;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.TEAM_LEAD_ID;

@DisplayName("ActionSubmittedAfterReworkIntegrationEvent outbound adapter")
class ActionSubmittedAfterReworkIntegrationEventTest {

    @Test
    void given_action_submitted_after_rework_when_mapped_then_public_contract_is_preserved() {
        ActionSubmittedAfterReworkEvent domainEvent =
                new ActionSubmittedAfterReworkEvent(
                        CHANGE_ID, CHANGE_KEY, ACTION_ID, List.of(TEAM_LEAD_ID), OCCURRED_ON);

        ActionSubmittedAfterReworkIntegrationEvent event =
                ActionSubmittedAfterReworkIntegrationEvent.fromDomainEvent(domainEvent);

        assertThat(event.eventId()).isEqualTo(domainEvent.getEventId());
        assertThat(event.changeId()).isEqualTo(CHANGE_ID);
        assertThat(event.changeKey()).isEqualTo(CHANGE_KEY.value());
        assertThat(event.actionId()).isEqualTo(ACTION_ID);
        assertThat(event.pendingTeamLeadIds()).containsExactly(TEAM_LEAD_ID.value());
        assertThat(event.occurredOn()).isEqualTo(OCCURRED_ON);
    }

    @Test
    void given_integration_event_when_annotation_is_checked_then_event_type_is_explicit() {
        PublishToOutbox annotation = ActionSubmittedAfterReworkIntegrationEvent.class
                .getAnnotation(PublishToOutbox.class);

        assertThat(annotation).isNotNull();
        assertThat(annotation.domainEvent()).isEqualTo(ActionSubmittedAfterReworkEvent.class);
        assertThat(annotation.eventType()).isEqualTo("ACTION_SUBMITTED_AFTER_REWORK");
    }
}
