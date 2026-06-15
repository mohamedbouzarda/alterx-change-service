package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.dxc.changeservice.seedwork.domain.exceptions.InvalidValueObjectException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.dxc.changeservice.change.domain.valueobjects.ValueObjectTestFixtures.nullString;

@DisplayName("TeamLeadId value object")
class TeamLeadIdTest {

    @Test
    void given_valid_team_lead_id_when_created_then_value_is_stripped() {
        TeamLeadId id = TeamLeadId.of("  team-lead-1  ");
        TeamLeadId expected = TeamLeadId.of("team-lead-1");

        assertThat(id.value()).isEqualTo("team-lead-1");
        assertThat(id)
                .isEqualTo(expected)
                .hasSameHashCodeAs(expected);
    }

    @Test
    void given_different_team_lead_ids_when_compared_then_they_are_not_equal() {
        TeamLeadId id = TeamLeadId.of("team-lead-1");

        assertThat(id)
                .isNotEqualTo(TeamLeadId.of("team-lead-2"))
                .isNotEqualTo("team-lead-1");
    }

    @Test
    void given_invalid_team_lead_id_when_created_then_invalid_value_object_exception_is_thrown() {
        String nullValue = nullString();

        assertThatThrownBy(() -> TeamLeadId.of(nullValue))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.TEAM_LEAD_ID_NOT_NULL_MESSAGE);
        assertThatThrownBy(() -> TeamLeadId.of(" "))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.TEAM_LEAD_ID_NOT_BLANK_MESSAGE);
    }
}
