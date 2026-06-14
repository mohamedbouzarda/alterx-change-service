package org.dxc.changeservice.outbox.domain.valueobjects;

import org.dxc.changeservice.outbox.domain.constraints.DomainConstraints;
import org.dxc.changeservice.seedwork.domain.exceptions.InvalidValueObjectException;

import java.util.Objects;

/**
 * Value object identifying the aggregate that produced an outbox event.
 *
 * @param <T> aggregate identifier type, usually {@link java.util.UUID} or
 *            {@link String}
 */
public final class AggregateId<T> {

    private final T value;

    private AggregateId(T value) {
        this.value = value;
    }

    /**
     * Creates a validated aggregate identifier.
     *
     * @param value aggregate identifier value
     * @param <T> identifier type
     * @return validated aggregate identifier
     */
    public static <T> AggregateId<T> of(T value) {
        if (value == null) throw new InvalidValueObjectException(DomainConstraints.AGGREGATE_ID_NOT_NULL_MESSAGE);
        if (value.toString().isBlank())
            throw new InvalidValueObjectException(DomainConstraints.AGGREGATE_ID_NOT_BLANK_MESSAGE);
        if (value.toString().length() > DomainConstraints.MAX_AGGREGATE_ID_LENGTH)
            throw new InvalidValueObjectException(DomainConstraints.MAX_AGGREGATE_ID_LENGTH_EXCEEDED_MESSAGE);
        return new AggregateId<>(value);
    }

    /**
     * Returns the raw aggregate identifier value.
     *
     * @return aggregate identifier
     */
    public T value() {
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
        if (!(o instanceof AggregateId<?> aggregateId)) return false;
        return Objects.equals(value, aggregateId.value);
    }
    /**
     * Returns a hash code consistent with equality.
     *
     * @return result
     */

    @Override
    public int hashCode() {
        return Objects.hashCode(value);
    }
    /**
     * Returns a diagnostic string representation.
     *
     * @return mapped value
     */

    @Override
    public String toString() {
        return value.toString();
    }
}
