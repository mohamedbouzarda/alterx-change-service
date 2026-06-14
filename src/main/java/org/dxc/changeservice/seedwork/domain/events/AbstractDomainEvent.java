package org.dxc.changeservice.seedwork.domain.events;

import java.time.Instant;
import java.util.UUID;

/**
 * Convenience base providing auto-generated eventId and occurredOn.
 */
public abstract class AbstractDomainEvent implements IDomainEvent {
    private final UUID eventId = UUID.randomUUID();
    private final Object aggregateRootId;
    private final Instant occurredOn;

    /**
     * Creates a domain event for the aggregate and occurrence time.
     *
     * @param aggregateRootId identifier of the aggregate that raised the event
     * @param occurredOn timestamp when the event occurred
     */
    protected AbstractDomainEvent(Object aggregateRootId, Instant occurredOn) {
        this.aggregateRootId = aggregateRootId;
        this.occurredOn = occurredOn;
    }

    /**
     * Returns the unique event identifier.
     *
     * @return event identifier
     */
    /**
     * Returns the event id.
     *
     * @return event id value
     */
    /**
     * Returns when this domain event occurred.
     *
     * @return occurrence timestamp
     */
    /**
     * Returns the occurred on.
     *
     * @return occurred on value
     */
    /**
     * Returns the identifier of the aggregate that raised this event.
     *
     * @return aggregate root identifier
     */
    /**
     * Returns the aggregate root id.
     *
     * @return aggregate root id value
     */
    @Override
    public UUID getEventId() {
        return eventId;
    }
    /**
     * Returns the get occurred on operation.
     *
     * @return result of the operation
     */

    @Override
    public Instant getOccurredOn() {
        return occurredOn;
    }
    /**
     * Returns the get aggregate root id operation.
     *
     * @return result of the operation
     */

    @Override
    public Object getAggregateRootId() {
        return aggregateRootId;
    }
}
