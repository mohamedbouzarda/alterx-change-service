package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.dxc.changeservice.shared.domain.exceptions.InvalidValueObjectException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.dxc.changeservice.change.domain.valueobjects.ValueObjectTestFixtures.nullString;

@DisplayName("ActionKey value object")
class ActionKeyTest {

    @Test
    void given_valid_action_key_when_created_then_value_object_equality_uses_value() {
        ActionKey key = ActionKey.of("CHG-202605-0001-ACT-01");
        ActionKey expected = ActionKey.of("CHG-202605-0001-ACT-01");

        assertThat(key.value()).isEqualTo("CHG-202605-0001-ACT-01");
        assertThat(key)
                .isEqualTo(expected)
                .hasSameHashCodeAs(expected);
        assertThat(key.toString()).isEqualTo("CHG-202605-0001-ACT-01");
    }

    @Test
    void given_change_key_and_index_when_created_then_action_key_is_built() {
        ChangeKey changeKey = ChangeKey.of("CHG-202605-0001");
        ActionKey actionKey = ActionKey.of(changeKey, 1);

        assertThat(actionKey.value()).isEqualTo("CHG-202605-0001-ACT-01");
    }

    @Test
    void given_null_change_key_when_creating_action_key_then_invalid_value_object_exception_is_thrown() {
        assertThatThrownBy(() -> ActionKey.of((ChangeKey) null, 1))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.CHANGE_KEY_NOT_NULL_MESSAGE);
    }

    @Test
    void given_different_action_keys_when_compared_then_they_are_not_equal() {
        ActionKey key = ActionKey.of("CHG-202605-0001-ACT-01");

        assertThat(key)
                .isNotEqualTo(ActionKey.of("CHG-202605-0001-ACT-02"))
                .isNotEqualTo("CHG-202605-0001-ACT-01");
    }

    @Test
    void given_valid_alternative_action_key_formats_when_created_then_accepted() {
        ActionKey keyWithLeadingZero = ActionKey.of("CHG-202605-0001-ACT-01");
        ActionKey keyWithoutActPrefix = ActionKey.of("CHG-202605-0001-01");
        ActionKey keyWithTwoDigits = ActionKey.of("CHG-202605-0001-ACT-99");

        assertThat(keyWithLeadingZero.value()).isEqualTo("CHG-202605-0001-ACT-01");
        assertThat(keyWithoutActPrefix.value()).isEqualTo("CHG-202605-0001-01");
        assertThat(keyWithTwoDigits.value()).isEqualTo("CHG-202605-0001-ACT-99");
    }

    @Test
    void given_invalid_action_key_when_created_then_invalid_value_object_exception_is_thrown() {
        String nullValue = nullString();

        assertThatThrownBy(() -> ActionKey.of(nullValue))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.ACTION_KEY_NOT_NULL_MESSAGE);
        assertThatThrownBy(() -> ActionKey.of(" "))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.ACTION_KEY_NOT_BLANK_MESSAGE);
        assertThatThrownBy(() -> ActionKey.of("CHG-202605-0001-ACT-1"))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessageContaining(DomainConstraints.ACTION_KEY_PATTERN_UNMATCHED_MESSAGE);
        assertThatThrownBy(() -> ActionKey.of("CHG-202605-0001-1"))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessageContaining(DomainConstraints.ACTION_KEY_PATTERN_UNMATCHED_MESSAGE);
        assertThatThrownBy(() -> ActionKey.of("BAD-202605-0001-ACT-01"))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessageContaining(DomainConstraints.ACTION_KEY_PATTERN_UNMATCHED_MESSAGE);
        assertThatThrownBy(() -> ActionKey.of("CHG-202605-0001"))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessageContaining(DomainConstraints.ACTION_KEY_PATTERN_UNMATCHED_MESSAGE);
        assertThatThrownBy(() -> ActionKey.of("CHG-202605-0001-ACT-"))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessageContaining(DomainConstraints.ACTION_KEY_PATTERN_UNMATCHED_MESSAGE);
    }

    @Test
    void given_action_key_exceeding_max_length_when_created_then_invalid_value_object_exception_is_thrown() {
        String tooLong = "CHG-202605-0001-ACT-12345678901234567890";
        assertThatThrownBy(() -> ActionKey.of(tooLong))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.ACTION_KEY_MAX_LENGTH_EXCEEDED_MESSAGE);
    }
}
