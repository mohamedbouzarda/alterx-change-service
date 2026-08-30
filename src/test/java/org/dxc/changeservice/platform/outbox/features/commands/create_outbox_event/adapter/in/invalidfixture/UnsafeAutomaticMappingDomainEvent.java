package org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.invalidfixture;

import org.dxc.changeservice.shared.domain.events.IDomainEvent;

import java.time.Instant;
import java.util.UUID;

/** Test-only event that intentionally exposes a String-to-UUID conversion. */
public final class UnsafeAutomaticMappingDomainEvent implements IDomainEvent {

    @Override
    public UUID getEventId() {
        return UUID.randomUUID();
    }

    @Override
    public String getAggregateRootId() {
        return "not-a-uuid";
    }

    @Override
    public Instant getOccurredOn() {
        return Instant.EPOCH;
    }
}
