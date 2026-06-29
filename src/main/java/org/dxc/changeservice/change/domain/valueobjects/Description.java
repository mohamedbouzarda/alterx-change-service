package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.dxc.changeservice.seedwork.domain.exceptions.IllegalValueObjectStateException;
import org.dxc.changeservice.seedwork.domain.exceptions.InvalidValueObjectException;
import org.dxc.changeservice.seedwork.utils.StringUtils;

import java.util.Objects;
import java.util.Optional;

/**
 * Immutable normalized description used by both a Change and an Action.
 *
 * <p>The type deliberately supports two domain contexts: {@link #required(String)}
 * rejects missing text, while {@link #of(String)} maps null or blank input to
 * {@link #empty()}. Present text cannot exceed
 * {@value DomainConstraints#DESCRIPTION_MAX_LENGTH} normalized characters.</p>
 *
 * @author SAADEN Yassin
 */
public final class Description {

    private final String value;

    private Description(String value) {
        this.value = value;
    }

    /** Returns the explicit absent value; callers should use this instead of null. */
    public static Description empty() {
        return new Description(null);
    }

    /**
     * Creates a present description.
     *
     * @throws InvalidValueObjectException when input is null, blank, or too long
     */
    public static Description required(String value) {
        if (value == null)
            throw new InvalidValueObjectException(DomainConstraints.DESCRIPTION_NOT_NULL_MESSAGE);
        if (value.isBlank())
            throw new InvalidValueObjectException(DomainConstraints.DESCRIPTION_NOT_BLANK_MESSAGE);
        return createPresent(value);
    }

    /**
     * Creates an optional description; null and blank input become {@link #empty()}.
     *
     * @throws InvalidValueObjectException when present normalized text is too long
     */
    public static Description of(String value) {
        if (value == null || value.isBlank()) return empty();
        return createPresent(value);
    }

    /** Returns present normalized text, or an empty Optional for the absent value. */
    public Optional<String> value() {
        return Optional.ofNullable(value);
    }

    /** Returns whether no description was supplied. */
    public boolean isEmpty() {
        return value == null;
    }

    /**
     * Returns present text for persistence contexts that require it.
     *
     * @throws IllegalValueObjectStateException when this is the absent value
     */
    public String asString() {
        if (value == null) throw new IllegalValueObjectStateException("Description is empty");
        return value;
    }

    private static Description createPresent(String value) {
        String normalized = Objects.requireNonNull(StringUtils.normalize(value));
        if (normalized.length() > DomainConstraints.DESCRIPTION_MAX_LENGTH)
            throw new InvalidValueObjectException(DomainConstraints.DESCRIPTION_MAX_LENGTH_EXCEEDED_MESSAGE);
        return new Description(normalized);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Description that)) return false;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value != null ? value : "";
    }
}
