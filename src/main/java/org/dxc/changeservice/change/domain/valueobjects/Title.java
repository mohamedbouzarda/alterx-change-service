package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.dxc.changeservice.seedwork.domain.exceptions.InvalidValueObjectException;
import org.dxc.changeservice.seedwork.utils.StringUtils;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Value Object representing the human-readable title of a {@code Change} or {@code Action}.
 *
 * <h2>Invariants</h2>
 * <ul>
 *   <li>Never null, never blank after normalization.</li>
 *   <li>Maximum {@value DomainConstraints#TITLE_MAX_LENGTH} characters, measured after normalization.</li>
 *   <li>Must not contain HTML/XML injection characters or ASCII control characters
 *       (see {@link DomainConstraints#TITLE_PATTERN} for the exact constraint).</li>
 *   <li>Leading/trailing whitespace is stripped; internal whitespace runs are
 *       collapsed to a single space by {@link StringUtils#normalize(String)}.</li>
 *   <li>Instances are immutable. The single private constructor is the sole
 *       construction path; there is no public constructor or setter.</li>
 * </ul>
 *
 * <h2>Equality</h2>
 * Two {@code Title} instances are equal if and only if their normalized values are equal.
 * This is value-object equality — identity ({@code ==}) is never meaningful for this type.
 *
 * @author SAADEN Yassin
 */
public final class Title {

    /**
     * Compiled once at class-load time; reused for every validation.
     * Compiling on every call would waste CPU and produce inconsistent
     * behaviour if the source constant were ever changed between calls
     * (which cannot happen here since it's {@code final}).
     */
    private static final Pattern VALID = Pattern.compile(DomainConstraints.TITLE_PATTERN);

    private final String value;

    private Title(String value) {
        this.value = value;
    }

    /**
     * Creates a validated, normalized {@code Title} from a value string.
     *
     * <p>Normalization (via {@link StringUtils#normalize(String)}) is applied before length and
     * pattern checks, so the caller does not need to pre-strip whitespace.
     *
     * @param value the value title string supplied by the caller; may contain leading/trailing
     *              whitespace but must not be {@code null} or blank after normalization
     * @return a new, immutable {@code Title} instance
     * @throws InvalidValueObjectException if {@code value} is {@code null}, blank after
     *                                     normalization, exceeds
     *                                     {@value DomainConstraints#TITLE_MAX_LENGTH}
     *                                     characters, or contains forbidden characters
     *                                     as defined by {@link DomainConstraints#TITLE_PATTERN}
     */
    public static Title of(String value) {
        if (value == null) throw new InvalidValueObjectException(DomainConstraints.TITLE_NOT_NULL_MESSAGE);
        if (value.isBlank()) throw new InvalidValueObjectException(DomainConstraints.TITLE_NOT_BLANK_MESSAGE);
        String normalized = Objects.requireNonNull(StringUtils.normalize(value));
        if (normalized.length() > DomainConstraints.TITLE_MAX_LENGTH)
            throw new InvalidValueObjectException(DomainConstraints.TITLE_MAX_LENGTH_EXCEEDED_MESSAGE);
        if (!VALID.matcher(normalized).matches())
            throw new InvalidValueObjectException(DomainConstraints.TITLE_PATTERN_UNMATCHED_MESSAGE);
        return new Title(normalized);
    }

    /**
     * Returns the normalized, validated title string.
     *
     * @return the title string; never {@code null}, never blank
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
        if (!(o instanceof Title title)) return false;
        return Objects.equals(value, title.value);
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
