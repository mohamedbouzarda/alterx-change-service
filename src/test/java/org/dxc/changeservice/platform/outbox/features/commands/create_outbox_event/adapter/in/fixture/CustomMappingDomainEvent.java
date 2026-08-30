package org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.fixture;

import org.dxc.changeservice.shared.domain.events.IDomainEvent;

import java.time.Instant;
import java.util.UUID;

/** Test-only domain event requiring custom explicit mapping. */
public final class CustomMappingDomainEvent implements IDomainEvent {

    private final UUID eventId;
    private final UUID aggregateRootId;
    private final String rawPayload;
    private final Instant occurredOn;

    public CustomMappingDomainEvent(UUID eventId, UUID aggregateRootId, String rawPayload, Instant occurredOn) {
        this.eventId = eventId;
        this.aggregateRootId = aggregateRootId;
        this.rawPayload = rawPayload;
        this.occurredOn = occurredOn;
    }

    @Override
    public UUID getEventId() {
        return eventId;
    }

    @Override
    public UUID getAggregateRootId() {
        return aggregateRootId;
    }

    public String getRawPayload() {
        return rawPayload;
    }

    @Override
    public Instant getOccurredOn() {
        return occurredOn;
    }
}
