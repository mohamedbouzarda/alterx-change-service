package org.dxc.changeservice.change.features.commands.cancel_change.adapter.out.messaging.producer;

import org.dxc.changeservice.change.domain.events.ChangeCancelledEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.CHANGE_ID;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.CHANGE_KEY;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.CHANGE_LEAD_ID;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.OCCURRED_ON;

@DisplayName("ChangeCancelledIntegrationEvent outbound adapter")
class ChangeCancelledIntegrationEventTest {

    @Test
    void given_change_cancelled_domain_event_when_mapped_then_public_integration_contract_is_preserved() {
        ChangeCancelledEvent domainEvent = new ChangeCancelledEvent(CHANGE_ID, CHANGE_KEY, CHANGE_LEAD_ID, OCCURRED_ON);

        ChangeCancelledIntegrationEvent event = ChangeCancelledIntegrationEvent.fromDomainEvent(domainEvent);

        assertThat(event.eventId()).isEqualTo(domainEvent.getEventId());
        assertThat(event.changeId()).isEqualTo(CHANGE_ID);
        assertThat(event.changeKey()).isEqualTo(CHANGE_KEY.value());
        assertThat(event.cancelledByChangeLeadId()).isEqualTo(CHANGE_LEAD_ID.value());
        assertThat(event.occurredOn()).isEqualTo(OCCURRED_ON);
    }

    @Test
    void given_integration_event_type_when_checked_then_outbox_annotation_targets_matching_domain_event() {
        PublishToOutbox annotation = ChangeCancelledIntegrationEvent.class.getAnnotation(PublishToOutbox.class);

        assertThat(annotation).isNotNull();
        assertThat(annotation.domainEvent()).isEqualTo(ChangeCancelledEvent.class);
    }
}
