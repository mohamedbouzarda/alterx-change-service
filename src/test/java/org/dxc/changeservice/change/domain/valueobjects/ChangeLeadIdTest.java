package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.dxc.changeservice.seedwork.domain.exceptions.InvalidValueObjectException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.dxc.changeservice.change.domain.valueobjects.ValueObjectTestFixtures.nullString;

@DisplayName("ChangeLeadId value object")
class ChangeLeadIdTest {

    @Test
    void given_valid_change_lead_id_when_created_then_value_is_stripped() {
        ChangeLeadId id = ChangeLeadId.of("  lead-1  ");

        assertThat(id.value()).isEqualTo("lead-1");
        assertThat(id).isEqualTo(ChangeLeadId.of("lead-1"));
    }

    @Test
    void given_invalid_change_lead_id_when_created_then_invalid_value_object_exception_is_thrown() {
        assertThatThrownBy(() -> ChangeLeadId.of(nullString()))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.CHANGE_LEAD_ID_NOT_NULL_MESSAGE);
        assertThatThrownBy(() -> ChangeLeadId.of(" "))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.CHANGE_LEAD_ID_NOT_BLANK_MESSAGE);
    }
}
