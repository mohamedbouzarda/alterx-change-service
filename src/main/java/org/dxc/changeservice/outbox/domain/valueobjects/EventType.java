package org.dxc.changeservice.outbox.domain.valueobjects;

import org.dxc.changeservice.outbox.domain.constraints.DomainConstraints;
import org.dxc.changeservice.seedwork.domain.exceptions.InvalidValueObjectException;

import java.util.Objects;

/**
 * Value object naming the domain event serialized into an outbox event.
 */
public final class EventType {

    private final String value;

    private EventType(String value) {
        this.value = value;
    }

    /**
     * Creates a validated event type.
     *
     * @param value event type name
     * @return validated event type
     */
    public static EventType of(String value) {
        if (value == null) throw new InvalidValueObjectException(DomainConstraints.EVENT_TYPE_NOT_NULL_MESSAGE);
        if (value.isBlank()) throw new InvalidValueObjectException(DomainConstraints.EVENT_TYPE_NOT_BLANK_MESSAGE);
        if (value.length() > DomainConstraints.MAX_EVENT_TYPE_LENGTH)
            throw new InvalidValueObjectException(DomainConstraints.MAX_EVENT_TYPE_LENGTH_EXCEEDED_MESSAGE);
        return new EventType(value);
    }

    /**
     * Returns the event type name.
     *
     * @return event type
     */
    public String value() {
        return value;
    }
    /**
     * Compares this object with another value for equality.
     *
     * @param o o value
     * @return result
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EventType eventType)) return false;
        return Objects.equals(value, eventType.value);
    }
    /**
     * Returns a hash code consistent with equality.
     *
     * @return result
     */

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
    /**
     * Returns a diagnostic string representation.
     *
     * @return mapped value
     */

    @Override
    public String toString() {
        return "EventType{" +
                "value='" + value + '\'' +
                '}';
    }
}
