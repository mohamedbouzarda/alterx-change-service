package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.dxc.changeservice.seedwork.domain.exceptions.InvalidValueObjectException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Change client campus identifier value object")
class ChangeClientCampusIdTest {

    @Test
    void given_valid_identifier_when_created_then_value_is_normalized() {
        ChangeClientCampusId campusId = ChangeClientCampusId.of("  campus-1  ");

        assertThat(campusId.value()).isEqualTo("campus-1");
    }

    @Test
    void given_null_identifier_when_created_then_validation_fails() {
        assertThatThrownBy(() -> ChangeClientCampusId.of(null))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.CHANGE_CLIENT_CAMPUS_ID_NOT_NULL_MESSAGE);
    }

    @Test
    void given_blank_identifier_when_created_then_validation_fails() {
        assertThatThrownBy(() -> ChangeClientCampusId.of(" "))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.CHANGE_CLIENT_CAMPUS_ID_NOT_BLANK_MESSAGE);
    }

    @Test
    void given_oversized_identifier_when_created_then_validation_fails() {
        String oversized = "x".repeat(DomainConstraints.CHANGE_CLIENT_CAMPUS_ID_MAX_LENGTH + 1);

        assertThatThrownBy(() -> ChangeClientCampusId.of(oversized))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.CHANGE_CLIENT_CAMPUS_ID_MAX_LENGTH_EXCEEDED_MESSAGE);
    }
}
