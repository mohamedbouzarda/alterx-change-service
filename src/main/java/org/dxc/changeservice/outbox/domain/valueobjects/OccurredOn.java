package org.dxc.changeservice.outbox.domain.valueobjects;

import org.dxc.changeservice.outbox.domain.constraints.DomainConstraints;
import org.dxc.changeservice.seedwork.domain.exceptions.InvalidValueObjectException;

import java.time.Instant;
import java.util.Objects;

/**
 * Value object representing when the source domain event occurred.
 */
public final class OccurredOn {
    private final Instant value;

    private OccurredOn(Instant value) {
        this.value = value;
    }

    /**
     * Creates a validated occurrence timestamp.
     *
     * @param occurredOn event occurrence timestamp
     * @return validated occurrence timestamp
     */
    public static OccurredOn of(Instant occurredOn) {
        if (occurredOn == null) throw new InvalidValueObjectException(DomainConstraints.OCCURRED_ON_NOT_NULL_MESSAGE);
        return new OccurredOn(occurredOn);
    }

    /**
     * Returns the occurrence timestamp.
     *
     * @return event occurrence timestamp
     */
    public Instant value() {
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
        if (!(o instanceof OccurredOn occurredOn)) return false;
        return Objects.equals(value, occurredOn.value);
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
        return "OccurredOn{" +
                "value=" + value +
                '}';
    }
}
