package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.dxc.changeservice.seedwork.domain.exceptions.IllegalValueObjectStateException;
import org.dxc.changeservice.seedwork.domain.exceptions.InvalidValueObjectException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.dxc.changeservice.change.domain.valueobjects.ValueObjectTestFixtures.nullString;

@DisplayName("RollbackPlan value object")
class RollbackPlanTest {

    @Test
    void given_required_rollback_plan_when_created_then_value_is_normalized() {
        RollbackPlan rollbackPlan = RollbackPlan.required("  Restore   backup  ");
        RollbackPlan expected = RollbackPlan.required("Restore backup");

        assertThat(rollbackPlan.value()).contains("Restore backup");
        assertThat(rollbackPlan.asString()).isEqualTo("Restore backup");
        assertThat(rollbackPlan.isEmpty()).isFalse();
        assertThat(rollbackPlan)
                .isEqualTo(expected)
                .hasSameHashCodeAs(expected);
    }

    @Test
    void given_optional_rollback_plan_with_null_or_blank_when_created_then_plan_is_empty() {
        assertThat(RollbackPlan.of(nullString()).isEmpty()).isTrue();
        assertThat(RollbackPlan.of(" ").value()).isEmpty();
    }

    @Test
    void given_empty_rollback_plan_when_as_string_is_called_then_illegal_state_is_thrown() {
        RollbackPlan rollbackPlan = RollbackPlan.empty();

        assertThatThrownBy(rollbackPlan::asString)
                .isInstanceOf(IllegalValueObjectStateException.class)
                .hasMessage("RollbackPlan is empty.");
    }

    @Test
    void given_invalid_required_rollback_plan_when_created_then_invalid_value_object_exception_is_thrown() {
        String nullValue = nullString();
        String tooLongValue = "a".repeat(DomainConstraints.ROLLBACK_PLAN_MAX_LENGTH + 1);

        assertThatThrownBy(() -> RollbackPlan.required(nullValue))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.ROLLBACK_PLAN_NOT_NULL_MESSAGE);
        assertThatThrownBy(() -> RollbackPlan.required(" "))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.ROLLBACK_PLAN_NOT_BLANK_MESSAGE);
        assertThatThrownBy(() -> RollbackPlan.required(tooLongValue))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.ROLLBACK_PLAN_MAX_LENGTH_EXCEEDED_MESSAGE);
    }

    @Test
    void given_different_rollback_plans_when_compared_then_they_are_not_equal() {
        RollbackPlan rollbackPlan = RollbackPlan.required("Restore backup");

        assertThat(rollbackPlan)
                .isNotEqualTo(RollbackPlan.required("Restore snapshot"))
                .isNotEqualTo("Restore backup");
    }

    @Test
    void given_rollback_plan_at_max_length_when_created_then_it_is_accepted() {
        String value = "a".repeat(DomainConstraints.ROLLBACK_PLAN_MAX_LENGTH);

        assertThat(RollbackPlan.required(value).asString()).isEqualTo(value);
        assertThat(RollbackPlan.of(value).asString()).isEqualTo(value);
    }

    @Test
    void given_optional_rollback_plan_over_max_length_when_created_then_invalid_value_object_exception_is_thrown() {
        String tooLongValue = "a".repeat(DomainConstraints.ROLLBACK_PLAN_MAX_LENGTH + 1);

        assertThatThrownBy(() -> RollbackPlan.of(tooLongValue))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.ROLLBACK_PLAN_MAX_LENGTH_EXCEEDED_MESSAGE);
    }
}
