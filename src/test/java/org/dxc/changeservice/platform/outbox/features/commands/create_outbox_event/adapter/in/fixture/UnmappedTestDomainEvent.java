package org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.fixture;

import org.dxc.changeservice.shared.domain.events.IDomainEvent;

import java.time.Instant;
import java.util.UUID;

/** Test-only unmapped domain event. */
public final class UnmappedTestDomainEvent implements IDomainEvent {

    private final UUID eventId;
    private final UUID aggregateRootId;
    private final Instant occurredOn;

    public UnmappedTestDomainEvent(UUID eventId, UUID aggregateRootId, Instant occurredOn) {
        this.eventId = eventId;
        this.aggregateRootId = aggregateRootId;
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

    @Override
    public Instant getOccurredOn() {
        return occurredOn;
    }
}
