package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.dxc.changeservice.seedwork.domain.exceptions.InvalidValueObjectException;
import org.dxc.changeservice.seedwork.utils.StringUtils;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Value object representing an attachment filename without its extension.
 *
 * <p>The value is normalized and restricted to user-safe filename characters.</p>
 *
 * @author SAADEN Yassin
 */
public final class AttachmentName {

    private static final Pattern VALID = Pattern.compile(DomainConstraints.ATTACHMENT_NAME_PATTERN);
    private static final int MAX_LENGTH = DomainConstraints.ATTACHMENT_NAME_MAX_LENGTH;
    private final String value;

    private AttachmentName(String value) {
        this.value = value;
    }

    /**
     * Creates a validated attachment name.
     *
     * @param value filename without extension
     * @return validated attachment name
     */
    public static AttachmentName of(String value) {
        if (value == null) throw new InvalidValueObjectException(DomainConstraints.ATTACHMENT_NAME_NOT_NULL_MESSAGE);
        if (value.isBlank()) throw new InvalidValueObjectException(DomainConstraints.ATTACHMENT_NAME_NOT_BLANK_MESSAGE);
        String normalized = Objects.requireNonNull(StringUtils.normalize(value));
        if (normalized.length() > MAX_LENGTH)
            throw new InvalidValueObjectException(DomainConstraints.ATTACHMENT_NAME_MAX_LENGTH_EXCEEDED_MESSAGE);
        if (!VALID.matcher(normalized).matches())
            throw new InvalidValueObjectException(DomainConstraints.ATTACHMENT_NAME_PATTERN_UNMATCHED_MESSAGE);
        return new AttachmentName(normalized);
    }

    /**
     * Returns the normalized attachment name.
     *
     * @return attachment name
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
        if (!(o instanceof AttachmentName attachmentName)) return false;
        return Objects.equals(value, attachmentName.value);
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
