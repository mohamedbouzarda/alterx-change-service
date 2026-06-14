package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.dxc.changeservice.seedwork.domain.exceptions.InvalidValueObjectException;
import org.dxc.changeservice.seedwork.utils.StringUtils;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Value object representing the extension part of an attachment filename.
 *
 * <p>The value is normalized to lowercase and must be alphanumeric without a
 * leading dot.</p>
 *
 * @author SAADEN Yassin
 */
public class AttachmentExtension {

    private static final Pattern VALID = Pattern.compile(DomainConstraints.ATTACHMENT_EXTENSION_PATTERN);
    private static final int MAX_LENGTH = DomainConstraints.ATTACHMENT_EXTENSION_MAX_LENGTH;
    private final String value;

    private AttachmentExtension(String value) {
        this.value = value;
    }

    /**
     * Creates a validated attachment extension.
     *
     * @param value extension value, without a dot
     * @return validated attachment extension
     */
    public static AttachmentExtension of(String value) {
        if (value == null)
            throw new InvalidValueObjectException(DomainConstraints.ATTACHMENT_EXTENSION_NOT_NULL_MESSAGE);
        if (value.isBlank())
            throw new InvalidValueObjectException(DomainConstraints.ATTACHMENT_EXTENSION_NOT_BLANK_MESSAGE);
        String normalized = Objects.requireNonNull(StringUtils.normalize(value)).toLowerCase();
        if (normalized.length() > MAX_LENGTH)
            throw new InvalidValueObjectException(DomainConstraints.ATTACHMENT_EXTENSION_MAX_LENGTH_EXCEEDED_MESSAGE);
        if (!VALID.matcher(normalized).matches())
            throw new InvalidValueObjectException(DomainConstraints.ATTACHMENT_EXTENSION_PATTERN_UNMATCHED_MESSAGE);
        return new AttachmentExtension(normalized);
    }

    /**
     * Returns the normalized extension.
     *
     * @return extension value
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
        if (!(o instanceof AttachmentExtension attachmentExtension)) return false;
        return Objects.equals(value, attachmentExtension.value);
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
