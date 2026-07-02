package org.dxc.changeservice.change.features.commands.record_outsourcing_manager_decision.adapter.out.messaging.producer;

import org.dxc.changeservice.change.domain.events.ChangeApprovedForSchedulingEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.UUID;

/** Minimal contract consumed by scheduler-service to create a schedule record. */
@PublishToOutbox(
        domainEvent = ChangeApprovedForSchedulingEvent.class,
        eventType = "CHANGE_APPROVED_FOR_SCHEDULING")
public record ChangeApprovedForSchedulingIntegrationEvent(
        UUID eventId,
        UUID changeId,
        Instant occurredOn
) {
    public static ChangeApprovedForSchedulingIntegrationEvent fromDomainEvent(
            ChangeApprovedForSchedulingEvent event
    ) {
        return new ChangeApprovedForSchedulingIntegrationEvent(
                event.getEventId(),
                UUID.fromString(event.getAggregateRootId().toString()),
                event.getOccurredOn());
    }
}
