package org.dxc.changeservice.seedwork.domain.entities;

import org.dxc.changeservice.seedwork.domain.events.IDomainEvent;

import java.util.*;

/**
 * Base class for aggregate roots that collect domain events.
 *
 * @param <ID> aggregate identifier type
 */
public abstract class AbstractAggregateRoot<ID> {
    /**
     * Aggregate identifier.
     */
    protected final ID id;
    private final Map<UUID, IDomainEvent> domainEvents;

    /**
     * Creates an aggregate root with the given identifier.
     *
     * @param id aggregate identifier
     */
    public AbstractAggregateRoot(ID id) {
        this.id = id;
        this.domainEvents = new LinkedHashMap<>();
    }

    /**
     * Returns the aggregate identifier.
     *
     * @return aggregate identifier
     */
    public ID getId() {
        return id;
    }

    /**
     * Returns a snapshot of all accumulated domain events and clears the internal list.
     * The application layer calls this after each command to dispatch events.
     *
     * @return accumulated domain events in insertion order
     */
    public List<IDomainEvent> pullDomainEvents() {
        List<IDomainEvent> snapshot = List.copyOf(domainEvents.values());
        clearDomainEvents();
        return snapshot;
    }


    /**
     * Adds one or more domain events to this aggregate's event buffer.
     *
     * @param domainEvents events to raise
     */
    public void raiseDomainEvents(IDomainEvent... domainEvents) {
        Arrays.stream(domainEvents).forEach(domainEvent -> this.domainEvents.put(domainEvent.getEventId(), domainEvent));
    }

    /**
     * Looks up a buffered domain event by event identifier.
     *
     * @param eventId event identifier
     * @return event if currently buffered
     */
    public Optional<IDomainEvent> getDomainEventById(UUID eventId) {
        return Optional.ofNullable(domainEvents.get(eventId));
    }

    /**
     * Removes a buffered domain event by event identifier.
     *
     * @param eventId event identifier
     */
    public void removeDomainEventById(UUID eventId) {
        domainEvents.remove(eventId);
    }

    /**
     * Removes the provided domain events from the buffer.
     *
     * @param domainEvents events to remove
     */
    public void removeDomainEvents(IDomainEvent... domainEvents) {
        Arrays.stream(domainEvents).forEach(domainEvent -> this.domainEvents.remove(domainEvent.getEventId()));
    }

    /**
     * Checks whether a domain event is currently buffered.
     *
     * @param eventId event identifier
     * @return {@code true} if the event exists in the buffer
     */
    public boolean containsDomainEvent(UUID eventId) {
        return domainEvents.containsKey(eventId);
    }

    /**
     * Clears all buffered domain events.
     */
    public void clearDomainEvents() {
        domainEvents.clear();
    }

}
