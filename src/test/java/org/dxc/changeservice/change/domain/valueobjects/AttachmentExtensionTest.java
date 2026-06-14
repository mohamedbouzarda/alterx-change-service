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

        assertThat(extension.value()).isEqualTo("pdf");
        assertThat(extension).isEqualTo(AttachmentExtension.of("pdf"));
    }

    @Test
    void given_invalid_attachment_extension_when_created_then_invalid_value_object_exception_is_thrown() {
        assertThatThrownBy(() -> AttachmentExtension.of(nullString()))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.ATTACHMENT_EXTENSION_NOT_NULL_MESSAGE);
        assertThatThrownBy(() -> AttachmentExtension.of(" "))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.ATTACHMENT_EXTENSION_NOT_BLANK_MESSAGE);
        assertThatThrownBy(() -> AttachmentExtension.of("tar.gz"))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.ATTACHMENT_EXTENSION_PATTERN_UNMATCHED_MESSAGE);
        assertThatThrownBy(() -> AttachmentExtension.of("a".repeat(DomainConstraints.ATTACHMENT_EXTENSION_MAX_LENGTH + 1)))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.ATTACHMENT_EXTENSION_MAX_LENGTH_EXCEEDED_MESSAGE);
    }
}
