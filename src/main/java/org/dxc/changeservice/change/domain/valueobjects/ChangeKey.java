package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.dxc.changeservice.seedwork.domain.exceptions.InvalidValueObjectException;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Value object representing a ChangeKey.
 * <p>
 * The ChangeKey is an identifier for a change in the system.
 * It is a string in the format "CHG-YYYYMM-NNNN", where:
 * - "CHG-" is a fixed prefix
 * - YYYYMM is the year and month in which the change was created
 * - NNNN is a sequential number assigned to each change in the system.
 * <p>
 * This class enforces the format of the ChangeKey and provides methods
 * to create and manipulate ChangeKeys.
 *
 * @author SAADEN Yassin
 */
public final class ChangeKey {

    /**
     * Pattern for validating the format of the ChangeKey.
     * <p>
     * Matches the string "CHG-YYYYMM-NNNN", where:
     * - "CHG-" is a fixed prefix
     * - YYYYMM is the year and month in which the change was created
     * - NNNN is a sequential number assigned to each change in the system.
     */
    private static final Pattern FORMAT = Pattern.compile(DomainConstraints.CHANGE_KEY_PATTERN);

    /**
     * The value of the ChangeKey.
     */
    private final String value;

    /**
     * Constructor for creating a ChangeKey object.
     *
     * @param value The value of the ChangeKey.
     */
    private ChangeKey(String value) {
        this.value = value;
    }

    /**
     * Factory method for creating a ChangeKey object from a string.
     *
     * @param value The string representation of the ChangeKey.
     * @return A new ChangeKey object.
     * @throws InvalidValueObjectException If the string is not in the format "CHG-YYYYMM-NNNN".
     */
    public static ChangeKey of(String value) {
        if (value == null)
            throw new InvalidValueObjectException(DomainConstraints.CHANGE_KEY_NOT_NULL_MESSAGE);
        if (value.isBlank()) throw new InvalidValueObjectException(DomainConstraints.CHANGE_KEY_NOT_BLANK_MESSAGE);
        if (!FORMAT.matcher(value).matches())
            throw new InvalidValueObjectException(DomainConstraints.CHANGE_KEY_PATTERN_UNMATCHED_MESSAGE + ", got: " + value);
        return new ChangeKey(value);
    }

    /**
     * Getter for the value of the ChangeKey.
     *
     * @return The value of the ChangeKey.
     */
    public String value() {
        return value;
    }

    /**
     * Checks if this ChangeKey is equal to another object.
     *
     * @param obj The object to compare to.
     * @return True if the objects are equal, false otherwise.
     */
    /**
     * Compares this object with another value for equality.
     *
     * @param obj obj value
     * @return result
     */
    /**
     * Calculates the hash code of this ChangeKey.
     *
     * @return The hash code of this ChangeKey.
     */
    /**
     * Returns a hash code consistent with equality.
     *
     * @return result
     */
    /**
     * Returns a string representation of the ChangeKey.
     *
     * @return The string representation of the ChangeKey.
     */
    /**
     * Returns a diagnostic string representation.
     *
     * @return mapped value
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof ChangeKey changeKey)) return false;
        return Objects.equals(value, changeKey.value);
    }
    /**
     * Returns the hash code operation.
     *
     * @return result of the operation
     */

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
    /**
     * Returns the to string operation.
     *
     * @return result of the operation
     */

    @Override
    public String toString() {
        return value;
    }
}
