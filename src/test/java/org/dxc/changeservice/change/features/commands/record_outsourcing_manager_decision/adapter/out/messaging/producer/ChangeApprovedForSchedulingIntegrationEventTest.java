package org.dxc.changeservice.change.features.commands.record_outsourcing_manager_decision.adapter.out.messaging.producer;

import org.dxc.changeservice.change.domain.events.ChangeApprovedForSchedulingEvent;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ChangeApprovedForSchedulingIntegrationEvent outbound adapter")
class ChangeApprovedForSchedulingIntegrationEventTest {

    @Test
    void given_approval_event_when_mapped_then_only_scheduler_correlation_data_is_exposed() {
        UUID changeId = UUID.randomUUID();
        Instant occurredOn = Instant.parse("2026-07-02T00:00:00Z");
        ChangeApprovedForSchedulingEvent domainEvent =
                new ChangeApprovedForSchedulingEvent(changeId, occurredOn);

        ChangeApprovedForSchedulingIntegrationEvent event =
                new ChangeApprovedForSchedulingIntegrationEventMapper().map(domainEvent);

        assertThat(event.eventId()).isEqualTo(domainEvent.getEventId());
        assertThat(event.changeId()).isEqualTo(changeId);
        assertThat(event.occurredOn()).isEqualTo(occurredOn);
    }

    @Test
    void given_contract_when_checked_then_it_maps_the_scheduling_event_type() {
        PublishToOutbox annotation =
                ChangeApprovedForSchedulingIntegrationEvent.class.getAnnotation(PublishToOutbox.class);

        assertThat(annotation.domainEvent()).isEqualTo(ChangeApprovedForSchedulingEvent.class);
        assertThat(annotation.eventType()).isEqualTo("CHANGE_APPROVED_FOR_SCHEDULING");
    }
}
