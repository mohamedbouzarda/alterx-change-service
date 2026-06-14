package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.dxc.changeservice.seedwork.domain.exceptions.IllegalValueObjectStateException;
import org.dxc.changeservice.seedwork.domain.exceptions.InvalidValueObjectException;
import org.dxc.changeservice.seedwork.utils.StringUtils;

import java.util.Objects;
import java.util.Optional;

/**
 * Value object representing a description of a change.
 * This class ensures that the description adheres to certain
 * constraints such as being within a maximum length of 4000 characters.
 * The description is nullable and can be empty.
 *
 * @author SAADEN Yassin
 */
public final class Description {

    private static final int MAX_LENGTH = DomainConstraints.DESCRIPTION_MAX_LENGTH;

    // The value of the description, can be null
    private final String value;

    /**
     * Creates a new instance of an empty description.
     */
    private Description(String value) {
        this.value = value;
    }

    /**
     * Factory method to create a new empty description.
     *
     * @return A new empty description.
     */
    public static Description empty() {
        return new Description(null);
    }

    /**
     * Factory method to create a new description with a required value.
     * Throws an exception if the value is null or blank or exceeds the maximum length.
     *
     * @param value The value of the description.
     * @return A new description with the given value.
     * @throws InvalidValueObjectException If the description cannot be created.
     */
    public static Description required(String value) {
        if (value == null) throw new InvalidValueObjectException(DomainConstraints.DESCRIPTION_NOT_NULL_MESSAGE);
        if (value.isBlank()) throw new InvalidValueObjectException(DomainConstraints.DESCRIPTION_NOT_BLANK_MESSAGE);
        if (value.length() > MAX_LENGTH)
            throw new InvalidValueObjectException(DomainConstraints.DESCRIPTION_MAX_LENGTH_EXCEEDED_MESSAGE);
        return new Description(StringUtils.normalize(value));
    }

    /**
     * Factory method to create a new description with an optional value.
     * If the value exceeds the maximum length, it is truncated.
     *
     * @param value The value of the description.
     * @return A new description with the given value.
     */
    public static Description of(String value) {
        if (value == null || value.isBlank()) return empty();
        String normalized = StringUtils.normalize(value);
        if (normalized == null) return empty();
        if (normalized.length() > MAX_LENGTH)
            throw new InvalidValueObjectException(DomainConstraints.DESCRIPTION_MAX_LENGTH_EXCEEDED_MESSAGE);
        return new Description(normalized);
    }

    /**
     * Returns the value of the description as an Optional.
     *
     * @return The value of the description wrapped in an Optional.
     */
    public Optional<String> value() {
        return Optional.ofNullable(value);
    }

    /**
     * Checks if the description is empty.
     *
     * @return True if the description is empty, false otherwise.
     */
    public boolean isEmpty() {
        return value == null || value.isBlank();
    }

    /**
     * Returns the value of the description as a string.
     * Throws an exception if the description is empty.
     *
     * @return The value of the description as a string.
     * @throws IllegalValueObjectStateException If the description is empty.
     */
    public String asString() {
        if (value == null) throw new IllegalValueObjectStateException("Description is empty");
        return value;
    }

    /**
     * Determines if this description is equal to another object.
     *
     * @param o The object to compare to.
     * @return True if the objects are equal, false otherwise.
     */
    /**
     * Compares this object with another value for equality.
     *
     * @param o o value
     * @return result
     */
    /**
     * Returns the hash code of this description.
     *
     * @return The hash code of this description.
     */
    /**
     * Returns a hash code consistent with equality.
     *
     * @return result
     */
    /**
     * Returns a string representation of the description.
     *
     * @return A string representation of the description.
     */
    /**
     * Returns a diagnostic string representation.
     *
     * @return mapped value
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Description description)) return false;
        return Objects.equals(value, description.value);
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
        return value != null ? value : "";
    }
}
