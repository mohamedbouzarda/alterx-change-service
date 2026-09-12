package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.dxc.changeservice.shared.domain.exceptions.InvalidValueObjectException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("TeamLeadReplacement value object")
class TeamLeadReplacementTest {

    @Test
    void given_valid_inputs_when_created_then_values_are_preserved() {
        PreviousAssignmentId previousId = PreviousAssignmentId.of(UUID.randomUUID());
        TeamLeadId teamLeadId = TeamLeadId.of("tl-100");

        TeamLeadReplacement replacement = TeamLeadReplacement.of(previousId, teamLeadId);

        assertThat(replacement.previousAssignmentId()).isEqualTo(previousId);
        assertThat(replacement.replacementTeamLeadId()).isEqualTo(teamLeadId);
        assertThat(replacement)
                .isEqualTo(TeamLeadReplacement.of(previousId, teamLeadId))
                .hasSameHashCodeAs(TeamLeadReplacement.of(previousId, teamLeadId));
    }

    @Test
    void given_null_previous_assignment_id_when_created_then_invalid_value_object_exception_is_thrown() {
        TeamLeadId teamLeadId = TeamLeadId.of("tl-100");

        assertThatThrownBy(() -> TeamLeadReplacement.of(null, teamLeadId))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.PREVIOUS_ASSIGNMENT_ID_NOT_NULL_MESSAGE);
    }

    @Test
    void given_null_replacement_team_lead_id_when_created_then_invalid_value_object_exception_is_thrown() {
        PreviousAssignmentId previousId = PreviousAssignmentId.of(UUID.randomUUID());

        assertThatThrownBy(() -> TeamLeadReplacement.of(previousId, null))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.TEAM_LEAD_ID_NOT_NULL_MESSAGE);
    }

    @Test
    void given_replacement_when_checked_against_self_and_other_types_then_equality_contract_holds() {
        PreviousAssignmentId previousId = PreviousAssignmentId.of(UUID.randomUUID());
        TeamLeadId teamLeadId = TeamLeadId.of("tl-100");
        TeamLeadReplacement replacement = TeamLeadReplacement.of(previousId, teamLeadId);

        assertThat(replacement.equals(replacement)).isTrue();
        assertThat(replacement.equals(null)).isFalse();
        assertThat(replacement.equals("not-a-replacement")).isFalse();
        assertThat(replacement.equals(TeamLeadReplacement.of(PreviousAssignmentId.of(UUID.randomUUID()), teamLeadId))).isFalse();
        assertThat(replacement.equals(TeamLeadReplacement.of(previousId, TeamLeadId.of("tl-200")))).isFalse();
        assertThat(replacement.toString()).contains("previousAssignmentId").contains("tl-100");
    }
}
