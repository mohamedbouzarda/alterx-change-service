package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.dxc.changeservice.seedwork.domain.exceptions.InvalidValueObjectException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.dxc.changeservice.change.domain.valueobjects.ValueObjectTestFixtures.nullString;

@DisplayName("AttachmentExtension value object")
class AttachmentExtensionTest {

    @Test
    void given_valid_attachment_extension_when_created_then_value_is_lowercase() {
        AttachmentExtension extension = AttachmentExtension.of(" PDF ");
        AttachmentExtension expected = AttachmentExtension.of("pdf");

        assertThat(extension.value()).isEqualTo("pdf");
        assertThat(extension)
                .isEqualTo(expected)
                .hasSameHashCodeAs(expected);
    }

    @Test
    void given_different_attachment_extensions_when_compared_then_they_are_not_equal() {
        AttachmentExtension extension = AttachmentExtension.of("pdf");

        assertThat(extension)
                .isNotEqualTo(AttachmentExtension.of("docx"))
                .isNotEqualTo("pdf");
    }

    @Test
    void given_attachment_extension_at_max_length_when_created_then_it_is_accepted() {
        String value = "a".repeat(DomainConstraints.ATTACHMENT_EXTENSION_MAX_LENGTH);

        assertThat(AttachmentExtension.of(value).value()).isEqualTo(value);
    }

    @Test
    void given_invalid_attachment_extension_when_created_then_invalid_value_object_exception_is_thrown() {
        String nullValue = nullString();
        String tooLongValue = "a".repeat(DomainConstraints.ATTACHMENT_EXTENSION_MAX_LENGTH + 1);

        assertThatThrownBy(() -> AttachmentExtension.of(nullValue))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.ATTACHMENT_EXTENSION_NOT_NULL_MESSAGE);
        assertThatThrownBy(() -> AttachmentExtension.of(" "))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.ATTACHMENT_EXTENSION_NOT_BLANK_MESSAGE);
        assertThatThrownBy(() -> AttachmentExtension.of("tar.gz"))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.ATTACHMENT_EXTENSION_PATTERN_UNMATCHED_MESSAGE);
        assertThatThrownBy(() -> AttachmentExtension.of(tooLongValue))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.ATTACHMENT_EXTENSION_MAX_LENGTH_EXCEEDED_MESSAGE);
    }
}
