package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.dxc.changeservice.seedwork.domain.exceptions.InvalidValueObjectException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.dxc.changeservice.change.domain.valueobjects.ValueObjectTestFixtures.nullString;

@DisplayName("ChangeKey value object")
class ChangeKeyTest {

    @Test
    void given_valid_change_key_when_created_then_value_object_equality_uses_value() {
        ChangeKey key = ChangeKey.of("CHG-202605-0001");
        ChangeKey expected = ChangeKey.of("CHG-202605-0001");

        assertThat(key.value()).isEqualTo("CHG-202605-0001");
        assertThat(key)
                .isEqualTo(expected)
                .hasSameHashCodeAs(expected);
    }

    @Test
    void given_different_change_keys_when_compared_then_they_are_not_equal() {
        ChangeKey key = ChangeKey.of("CHG-202605-0001");

        assertThat(key)
                .isNotEqualTo(ChangeKey.of("CHG-202605-0002"))
                .isNotEqualTo("CHG-202605-0001");
    }

    @Test
    void given_invalid_change_key_when_created_then_invalid_value_object_exception_is_thrown() {
        String nullValue = nullString();

        assertThatThrownBy(() -> ChangeKey.of(nullValue))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.CHANGE_KEY_NOT_NULL_MESSAGE);
        assertThatThrownBy(() -> ChangeKey.of(" "))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.CHANGE_KEY_NOT_BLANK_MESSAGE);
        assertThatThrownBy(() -> ChangeKey.of("BAD-202605-0001"))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessageContaining(DomainConstraints.CHANGE_KEY_PATTERN_UNMATCHED_MESSAGE);
    }
}
