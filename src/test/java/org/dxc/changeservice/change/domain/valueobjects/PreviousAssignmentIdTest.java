package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.dxc.changeservice.seedwork.domain.exceptions.InvalidValueObjectException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("PreviousAssignmentId value object")
class PreviousAssignmentIdTest {

    @Test
    void given_valid_assignment_id_when_created_then_value_is_preserved() {
        UUID value = UUID.randomUUID();

        PreviousAssignmentId id = PreviousAssignmentId.of(value);

        assertThat(id.value()).isEqualTo(value);
        assertThat(id)
                .isEqualTo(PreviousAssignmentId.of(value))
                .hasSameHashCodeAs(PreviousAssignmentId.of(value));
    }

    @Test
    void given_different_assignment_ids_when_compared_then_they_are_not_equal() {
        PreviousAssignmentId id = PreviousAssignmentId.of(UUID.randomUUID());

        assertThat(id)
                .isNotEqualTo(PreviousAssignmentId.of(UUID.randomUUID()))
                .isNotEqualTo(id.value());
    }

    @Test
    void given_null_assignment_id_when_created_then_invalid_value_object_exception_is_thrown() {
        assertThatThrownBy(() -> PreviousAssignmentId.of(null))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.PREVIOUS_ASSIGNMENT_ID_NOT_NULL_MESSAGE);
    }
}
