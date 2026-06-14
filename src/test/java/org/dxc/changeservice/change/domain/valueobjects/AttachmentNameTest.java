package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.dxc.changeservice.seedwork.domain.exceptions.InvalidValueObjectException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.dxc.changeservice.change.domain.valueobjects.ValueObjectTestFixtures.nullString;

@DisplayName("AttachmentName value object")
class AttachmentNameTest {

    @Test
    void given_valid_attachment_name_when_created_then_value_is_normalized() {
        AttachmentName name = AttachmentName.of("  release   note-1  ");

        assertThat(name.value()).isEqualTo("release note-1");
        assertThat(name).isEqualTo(AttachmentName.of("release note-1"));
    }

    @Test
    void given_invalid_attachment_name_when_created_then_invalid_value_object_exception_is_thrown() {
        assertThatThrownBy(() -> AttachmentName.of(nullString()))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.ATTACHMENT_NAME_NOT_NULL_MESSAGE);
        assertThatThrownBy(() -> AttachmentName.of(" "))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.ATTACHMENT_NAME_NOT_BLANK_MESSAGE);
        assertThatThrownBy(() -> AttachmentName.of("-bad"))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.ATTACHMENT_NAME_PATTERN_UNMATCHED_MESSAGE);
        assertThatThrownBy(() -> AttachmentName.of("a".repeat(DomainConstraints.ATTACHMENT_NAME_MAX_LENGTH + 2)))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.ATTACHMENT_NAME_MAX_LENGTH_EXCEEDED_MESSAGE);
    }
}
