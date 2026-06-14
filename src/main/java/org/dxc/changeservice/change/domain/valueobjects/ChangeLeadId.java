package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.dxc.changeservice.seedwork.domain.exceptions.InvalidValueObjectException;

import java.util.Objects;

/**
 * Value Object: ChangeLeadId — opaque reference to a User in the Identity Service.
 * Prevents primitive obsession on the cross-service ID field.
 *
 * @author SAADEN Yassin
 */
public final class ChangeLeadId {

    private final String value;

    private ChangeLeadId(String value) {
        this.value = value;
    }

    /**
     * Creates a validated Change Lead identifier.
     *
     * @param value external user identifier
     * @return validated Change Lead identifier
     */
    public static ChangeLeadId of(String value) {
        if (value == null) throw new InvalidValueObjectException(DomainConstraints.CHANGE_LEAD_ID_NOT_NULL_MESSAGE);
        if (value.isBlank()) throw new InvalidValueObjectException(DomainConstraints.CHANGE_LEAD_ID_NOT_BLANK_MESSAGE);
        return new ChangeLeadId(value.strip());
    }

    /**
     * Returns the normalized external user identifier.
     *
     * @return Change Lead identifier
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
        if (!(o instanceof ChangeLeadId changeLeadId)) return false;
        return Objects.equals(value, changeLeadId.value);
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
        return value;
    }
}
