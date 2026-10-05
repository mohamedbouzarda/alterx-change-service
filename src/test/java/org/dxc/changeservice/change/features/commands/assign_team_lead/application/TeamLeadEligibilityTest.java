package org.dxc.changeservice.change.features.commands.assign_team_lead.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.exceptions.TeamLeadNotEligibleException;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.port.out.UserAccessContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.CLIENT_CAMPUS_ID;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.OTHER_CAMPUS_ID;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.OWNER_CAMPUS_ID;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.draftChange;

@DisplayName("Team Lead eligibility policy")
class TeamLeadEligibilityTest {

    private static final String USER_ID = "internal-user-id";
    private static final String AUTH_ID = "keycloak-subject-1";

    private final Change change = draftChange();

    private static UserAccessContext context(boolean active, Set<String> roles, String campusId, String authId) {
        return new UserAccessContext(USER_ID, active, roles, campusId, authId);
    }

    @Test
    void given_an_eligible_candidate_when_checked_then_the_identity_provider_subject_is_returned() {
        TeamLeadId recorded = TeamLeadEligibility.requireEligible(
                context(true, Set.of("TEAM_LEAD"), OWNER_CAMPUS_ID, AUTH_ID), USER_ID, change);

        assertThat(recorded.value()).isEqualTo(AUTH_ID);
    }

    @Test
    void given_a_campus_written_in_another_case_when_checked_then_it_still_matches() {
        TeamLeadId recorded = TeamLeadEligibility.requireEligible(
                context(true, Set.of("TEAM_LEAD"), OWNER_CAMPUS_ID.toUpperCase(), AUTH_ID), USER_ID, change);

        assertThat(recorded.value()).isEqualTo(AUTH_ID);
    }

    @Test
    void given_a_candidate_without_identity_provider_subject_when_checked_then_not_eligible() {
        assertThatThrownBy(() -> TeamLeadEligibility.requireEligible(
                context(true, Set.of("TEAM_LEAD"), OWNER_CAMPUS_ID, null), USER_ID, change))
                .isInstanceOf(TeamLeadNotEligibleException.class);
        assertThatThrownBy(() -> TeamLeadEligibility.requireEligible(
                context(true, Set.of("TEAM_LEAD"), OWNER_CAMPUS_ID, "  "), USER_ID, change))
                .isInstanceOf(TeamLeadNotEligibleException.class);
    }

    @Test
    void given_other_campuses_or_unknown_campus_when_checked_then_not_eligible() {
        for (String campus : new String[]{OTHER_CAMPUS_ID, CLIENT_CAMPUS_ID, null}) {
            assertThatThrownBy(() -> TeamLeadEligibility.requireEligible(
                    context(true, Set.of("TEAM_LEAD"), campus, AUTH_ID), USER_ID, change))
                    .isInstanceOf(TeamLeadNotEligibleException.class);
        }
    }

    @Test
    void given_inactive_account_wrong_role_or_mismatched_id_when_checked_then_not_eligible() {
        assertThatThrownBy(() -> TeamLeadEligibility.requireEligible(
                context(false, Set.of("TEAM_LEAD"), OWNER_CAMPUS_ID, AUTH_ID), USER_ID, change))
                .isInstanceOf(TeamLeadNotEligibleException.class);
        assertThatThrownBy(() -> TeamLeadEligibility.requireEligible(
                context(true, Set.of("CHANGE_LEAD"), OWNER_CAMPUS_ID, AUTH_ID), USER_ID, change))
                .isInstanceOf(TeamLeadNotEligibleException.class);
        assertThatThrownBy(() -> TeamLeadEligibility.requireEligible(
                context(true, Set.of("TEAM_LEAD"), OWNER_CAMPUS_ID, AUTH_ID), "someone-else", change))
                .isInstanceOf(TeamLeadNotEligibleException.class);
    }
}
