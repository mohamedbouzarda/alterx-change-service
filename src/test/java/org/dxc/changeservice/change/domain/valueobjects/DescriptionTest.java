package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.dxc.changeservice.seedwork.domain.exceptions.IllegalValueObjectStateException;
import org.dxc.changeservice.seedwork.domain.exceptions.InvalidValueObjectException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.dxc.changeservice.change.domain.valueobjects.ValueObjectTestFixtures.nullString;

@DisplayName("Description value object")
class DescriptionTest {

    @Test
    void given_required_description_when_created_then_value_is_normalized() {
        Description description = Description.required("  Deploy   release  ");

        assertThat(description.value()).contains("Deploy release");
        assertThat(description.asString()).isEqualTo("Deploy release");
        assertThat(description.isEmpty()).isFalse();
    }

    @Test
    void given_optional_description_with_null_or_blank_when_created_then_description_is_empty() {
        assertThat(Description.of(nullString()).isEmpty()).isTrue();
        assertThat(Description.of(" ").value()).isEmpty();
    }

    @Test
    void given_empty_description_when_as_string_is_called_then_illegal_state_is_thrown() {
        assertThatThrownBy(() -> Description.empty().asString())
                .isInstanceOf(IllegalValueObjectStateException.class)
                .hasMessage("Description is empty");
    }

    @Test
    void given_invalid_required_description_when_created_then_invalid_value_object_exception_is_thrown() {
        assertThatThrownBy(() -> Description.required(nullString()))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.DESCRIPTION_NOT_NULL_MESSAGE);
        assertThatThrownBy(() -> Description.required(" "))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.DESCRIPTION_NOT_BLANK_MESSAGE);
        assertThatThrownBy(() -> Description.required("a".repeat(DomainConstraints.DESCRIPTION_MAX_LENGTH + 1)))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.DESCRIPTION_MAX_LENGTH_EXCEEDED_MESSAGE);
    }
}
