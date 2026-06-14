package org.dxc.changeservice.seedwork.domain.events;

import java.time.Instant;
import java.util.UUID;

/**
 * Marker interface for all domain events in the Change bounded context.
 * Deliberately kept as an interface — no framework coupling, no Serializable requirement.
 */
public interface IDomainEvent{
    /**
     * Returns the unique identifier for this event instance.
     *
     * @return event identifier
     */
    UUID getEventId();

    /**
     * Returns the timestamp when the event occurred.
     *
     * @return occurrence timestamp
     */
    Instant getOccurredOn();

    /**
     * Returns the identifier of the aggregate root that raised the event.
     *
     * @return aggregate root identifier
     */
    Object getAggregateRootId();
}
