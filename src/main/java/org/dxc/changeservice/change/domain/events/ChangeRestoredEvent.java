package org.dxc.changeservice.change.domain.events;

import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.shared.domain.events.AbstractDomainEvent;

import java.time.Instant;

/**
 * Domain event raised when a soft-deleted Change is restored without changing
 * its existing lifecycle state.
 *
 */
public class ChangeRestoredEvent extends AbstractDomainEvent {
    private final ChangeKey key;
    private final ChangeLeadId restoredByChangeLeadId;

    /**
     * Creates a change-restored event.
     *
     * @param aggregateRootId change aggregate identifier
     * @param key change business key
     * @param restoredByChangeLeadId Change Lead who restored the change
     * @param occurredOn event occurrence timestamp
     */
    public ChangeRestoredEvent(Object aggregateRootId, ChangeKey key, ChangeLeadId restoredByChangeLeadId, Instant occurredOn) {
        super(aggregateRootId, occurredOn);
        this.key = key;
        this.restoredByChangeLeadId = restoredByChangeLeadId;
    }

    /**
     * Returns the change business key.
     *
     * @return change key
     */
    public ChangeKey getKey() {
        return key;
    }

    /**
     * Returns the Change Lead who restored the change.
     *
     * @return Change Lead identifier
     */
    public ChangeLeadId getRestoredByChangeLeadId() {
        return restoredByChangeLeadId;
    }
}
