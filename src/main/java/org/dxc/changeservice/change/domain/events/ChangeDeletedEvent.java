package org.dxc.changeservice.change.domain.events;

import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.seedwork.domain.events.AbstractDomainEvent;

import java.time.Instant;

/**
 * Domain event raised when a change is deleted.
 *
 * @author SAADEN Yassin
 */
public class ChangeDeletedEvent extends AbstractDomainEvent {
    private final ChangeKey key;
    private final ChangeLeadId deletedByChangeLeadId;

    /**
     * Creates a change-deleted event.
     *
     * @param aggregateRootId change aggregate identifier
     * @param key change business key
     * @param deletedByChangeLeadId Change Lead who deleted the change
     * @param occurredOn event occurrence timestamp
     */
    public ChangeDeletedEvent(Object aggregateRootId, ChangeKey key, ChangeLeadId deletedByChangeLeadId, Instant occurredOn) {
        super(aggregateRootId, occurredOn);
        this.key = key;
        this.deletedByChangeLeadId = deletedByChangeLeadId;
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
     * Returns the Change Lead who deleted the change.
     *
     * @return Change Lead identifier
     */
    public ChangeLeadId getDeletedByChangeLeadId() {
        return deletedByChangeLeadId;
    }
}
