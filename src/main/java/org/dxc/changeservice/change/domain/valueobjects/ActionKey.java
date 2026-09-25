package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.dxc.changeservice.shared.domain.exceptions.InvalidValueObjectException;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Value object representing an ActionKey.
 * <p>
 * The ActionKey is an identifier for an action in the system.
 * It is a string in the format "CHG-YYYYMM-NNNN-ACT-01", where:
 * - "CHG-YYYYMM-NNNN" is the parent Change Key
 * - "-ACT-NN" is the action suffix and 2-digit sequential number assigned to each action in the change.
 * <p>
 * This class enforces the format of the ActionKey and provides methods
 * to create and manipulate ActionKeys.
 *
 */
public final class ActionKey {

    /**
     * Pattern for validating the format of the ActionKey.
     * <p>
     * Matches the string "CHG-YYYYMM-NNNN-ACT-01" (or "CHG-YYYYMM-NNNN-ACT-NN").
     */
    private static final Pattern FORMAT = Pattern.compile(DomainConstraints.ACTION_KEY_PATTERN);

    /**
     * The value of the ActionKey.
     */
    private final String value;

    /**
     * Constructor for creating an ActionKey object.
     *
     * @param value The value of the ActionKey.
     */
    private ActionKey(String value) {
        this.value = value;
    }

    /**
     * Factory method for creating an ActionKey object from a string.
     *
     * @param value The string representation of the ActionKey.
     * @return A new ActionKey object.
     * @throws InvalidValueObjectException If the string is null, blank, exceeds max length, or does not match format.
     */
    public static ActionKey of(String value) {
        if (value == null)
            throw new InvalidValueObjectException(DomainConstraints.ACTION_KEY_NOT_NULL_MESSAGE);
        if (value.isBlank()) throw new InvalidValueObjectException(DomainConstraints.ACTION_KEY_NOT_BLANK_MESSAGE);
        if (value.length() > DomainConstraints.ACTION_KEY_MAX_LENGTH)
            throw new InvalidValueObjectException(DomainConstraints.ACTION_KEY_MAX_LENGTH_EXCEEDED_MESSAGE);
        if (!FORMAT.matcher(value).matches())
            throw new InvalidValueObjectException(DomainConstraints.ACTION_KEY_PATTERN_UNMATCHED_MESSAGE + ", got: " + value);
        return new ActionKey(value);
    }

    /**
     * Factory method for creating an ActionKey object from a parent ChangeKey and sequential index.
     *
     * @param changeKey The parent ChangeKey.
     * @param sequenceNumber The 1-based sequential action number within the change.
     * @return A new ActionKey object.
     */
    public static ActionKey of(ChangeKey changeKey, int sequenceNumber) {
        if (changeKey == null)
            throw new InvalidValueObjectException(DomainConstraints.CHANGE_KEY_NOT_NULL_MESSAGE);
        return of(String.format("%s-ACT-%02d", changeKey.value(), sequenceNumber));
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof ActionKey actionKey)) return false;
        return Objects.equals(value, actionKey.value);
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
