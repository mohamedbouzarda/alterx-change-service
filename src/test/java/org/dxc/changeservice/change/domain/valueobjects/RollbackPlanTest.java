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

        assertThat(rollbackPlan.value()).contains("Restore backup");
        assertThat(rollbackPlan.asString()).isEqualTo("Restore backup");
        assertThat(rollbackPlan.isEmpty()).isFalse();
    }

    @Test
    void given_optional_rollback_plan_with_null_or_blank_when_created_then_plan_is_empty() {
        assertThat(RollbackPlan.of(nullString()).isEmpty()).isTrue();
        assertThat(RollbackPlan.of(" ").value()).isEmpty();
    }

    @Test
    void given_empty_rollback_plan_when_as_string_is_called_then_illegal_state_is_thrown() {
        assertThatThrownBy(() -> RollbackPlan.empty().asString())
                .isInstanceOf(IllegalValueObjectStateException.class)
                .hasMessage("RollbackPlan is empty.");
    }

    @Test
    void given_invalid_required_rollback_plan_when_created_then_invalid_value_object_exception_is_thrown() {
        assertThatThrownBy(() -> RollbackPlan.required(nullString()))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.ROLLBACK_PLAN_NOT_NULL_MESSAGE);
        assertThatThrownBy(() -> RollbackPlan.required(" "))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.ROLLBACK_PLAN_NOT_BLANK_MESSAGE);
        assertThatThrownBy(() -> RollbackPlan.required("a".repeat(DomainConstraints.ROLLBACK_PLAN_MAX_LENGTH + 1)))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.ROLLBACK_PLAN_MAX_LENGTH_EXCEEDED_MESSAGE);
    }
}
