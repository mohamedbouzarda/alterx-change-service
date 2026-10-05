package org.dxc.changeservice.change.features.commands.assign_team_lead.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.exceptions.TeamLeadNotEligibleException;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.port.out.UserAccessContext;

/**
 * Single source of truth for who may be assigned as a Team Lead on a Change.
 *
 * <p>Used by every use case that can attach a Team Lead to an Action (assign, bulk assign,
 * replace, bulk replace), so none of them can bypass a rule. A candidate is eligible only when
 * the account is the requested user, is active, holds the {@code TEAM_LEAD} role and belongs
 * to the Change's <em>owner</em> campus. The client campus plays no part in eligibility, and an
 * unknown campus fails closed. The Team Lead is recorded under their identity-provider subject.</p>
 */
public final class TeamLeadEligibility {

    private static final String TEAM_LEAD_ROLE = "TEAM_LEAD";

    private TeamLeadEligibility() {
    }

    /**
     * Verifies that the candidate may be assigned to the Change.
     *
     * @param candidate access context returned by User Service for the candidate
     * @param teamLeadId identifier the caller asked to assign
     * @param change Change the Team Lead would be assigned on
     * @return the identifier under which the Team Lead must be recorded: the identity-provider subject, which is
     *         what the Team Lead's own token carries when they later decide, read or complete the Action
     * @throws TeamLeadNotEligibleException when any eligibility rule is not met
     */
    public static TeamLeadId requireEligible(UserAccessContext candidate, String teamLeadId, Change change) {
        if (!candidate.id().equals(teamLeadId)
                || !candidate.active()
                || !candidate.roles().contains(TEAM_LEAD_ROLE))
            throw new TeamLeadNotEligibleException(teamLeadId);

        String ownerCampusId = change.getOwnerCampusId().value();
        if (candidate.campusId() == null || !candidate.campusId().equalsIgnoreCase(ownerCampusId))
            throw new TeamLeadNotEligibleException(teamLeadId, "not a member of the Change's owner campus");

        if (candidate.authId() == null || candidate.authId().isBlank())
            throw new TeamLeadNotEligibleException(teamLeadId, "no identity-provider account is linked to this user");
        return TeamLeadId.of(candidate.authId());
    }
}
