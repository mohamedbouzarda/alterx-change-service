package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.dxc.changeservice.seedwork.domain.exceptions.InvalidValueObjectException;

import java.util.Objects;

/** Opaque campus identifier used by a Change. */
public final class CampusId {
    private final String value;

    private CampusId(String value) {
        this.value = value;
    }

    public static CampusId of(String value) {
        if (value == null) {
            throw new InvalidValueObjectException(
                    DomainConstraints.CAMPUS_ID_NOT_NULL_MESSAGE);
        }
        if (value.isBlank()) {
            throw new InvalidValueObjectException(
                    DomainConstraints.CAMPUS_ID_NOT_BLANK_MESSAGE);
        }
        String normalized = value.strip();
        if (normalized.length() > DomainConstraints.CAMPUS_ID_MAX_LENGTH) {
            throw new InvalidValueObjectException(
                    DomainConstraints.CAMPUS_ID_MAX_LENGTH_EXCEEDED_MESSAGE);
        }
        return new CampusId(normalized);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof CampusId that)) return false;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
