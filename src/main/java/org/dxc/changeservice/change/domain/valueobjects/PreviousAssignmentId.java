package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.dxc.changeservice.seedwork.domain.exceptions.InvalidValueObjectException;

import java.util.Objects;
import java.util.UUID;

/**
 * Value Object: identifier of the review assignment superseded by a newer one.
 *
 * @author SAADEN Yassin
 */
public final class PreviousAssignmentId {

    private final UUID value;

    private PreviousAssignmentId(UUID value) {
        this.value = value;
    }

    /**
     * Creates a validated previous assignment identifier.
     *
     * @param value assignment identifier
     * @return validated identifier
     */
    public static PreviousAssignmentId of(UUID value) {
        if (value == null)
            throw new InvalidValueObjectException(
                    DomainConstraints.PREVIOUS_ASSIGNMENT_ID_NOT_NULL_MESSAGE);
        return new PreviousAssignmentId(value);
    }

    /** Returns the wrapped assignment identifier. */
    public UUID value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PreviousAssignmentId that)) return false;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
