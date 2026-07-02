package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.dxc.changeservice.seedwork.domain.exceptions.InvalidValueObjectException;

import java.util.Objects;

/** Opaque identifier of the client campus associated with a Change. */
public final class ChangeClientCampusId {
    private final String value;

    private ChangeClientCampusId(String value) {
        this.value = value;
    }

    public static ChangeClientCampusId of(String value) {
        if (value == null) {
            throw new InvalidValueObjectException(
                    DomainConstraints.CHANGE_CLIENT_CAMPUS_ID_NOT_NULL_MESSAGE);
        }
        if (value.isBlank()) {
            throw new InvalidValueObjectException(
                    DomainConstraints.CHANGE_CLIENT_CAMPUS_ID_NOT_BLANK_MESSAGE);
        }
        String normalized = value.strip();
        if (normalized.length() > DomainConstraints.CHANGE_CLIENT_CAMPUS_ID_MAX_LENGTH) {
            throw new InvalidValueObjectException(
                    DomainConstraints.CHANGE_CLIENT_CAMPUS_ID_MAX_LENGTH_EXCEEDED_MESSAGE);
        }
        return new ChangeClientCampusId(normalized);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ChangeClientCampusId that)) return false;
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
