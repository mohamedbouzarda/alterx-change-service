package org.dxc.changeservice.change.domain.events;

import org.dxc.changeservice.seedwork.domain.events.AbstractDomainEvent;

import java.time.Instant;
import java.util.UUID;

/** Domain event raised when an approved change must be registered by scheduler-service. */
public final class ChangeApprovedForSchedulingEvent extends AbstractDomainEvent {

    public ChangeApprovedForSchedulingEvent(UUID changeId, Instant occurredOn) {
        super(changeId, occurredOn);
    }
}
