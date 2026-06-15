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
        AttachmentName expected = AttachmentName.of("release note-1");

        assertThat(name.value()).isEqualTo("release note-1");
        assertThat(name)
                .isEqualTo(expected)
                .hasSameHashCodeAs(expected);
    }

    @Test
    void given_different_attachment_names_when_compared_then_they_are_not_equal() {
        AttachmentName name = AttachmentName.of("release note-1");

        assertThat(name)
                .isNotEqualTo(AttachmentName.of("rollback note-1"))
                .isNotEqualTo("release note-1");
    }

    @Test
    void given_attachment_name_at_max_length_when_created_then_it_is_accepted() {
        String value = "a".repeat(DomainConstraints.ATTACHMENT_NAME_MAX_LENGTH);

        assertThat(AttachmentName.of(value).value()).isEqualTo(value);
    }

    @Test
    void given_invalid_attachment_name_when_created_then_invalid_value_object_exception_is_thrown() {
        String nullValue = nullString();
        String tooLongValue = "a".repeat(DomainConstraints.ATTACHMENT_NAME_MAX_LENGTH + 2);

        assertThatThrownBy(() -> AttachmentName.of(nullValue))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.ATTACHMENT_NAME_NOT_NULL_MESSAGE);
        assertThatThrownBy(() -> AttachmentName.of(" "))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.ATTACHMENT_NAME_NOT_BLANK_MESSAGE);
        assertThatThrownBy(() -> AttachmentName.of("-bad"))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.ATTACHMENT_NAME_PATTERN_UNMATCHED_MESSAGE);
        assertThatThrownBy(() -> AttachmentName.of(tooLongValue))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.ATTACHMENT_NAME_MAX_LENGTH_EXCEEDED_MESSAGE);
    }
}
