package org.dxc.changeservice.change.features.commands.unassign_team_leads.adapter.in.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import org.dxc.changeservice.change.domain.policy.DomainConstraints;

import java.util.List;

/**
 * Inbound adapter request payload for unassigning pending team leads.
 *
 * @param teamLeadIds list of Team Lead identifiers to unassign
 */
public record UnassignTeamLeadsRequest(
        @NotEmpty(message = "You must provide at least one team lead ID.")
        List<@NotBlank(message = DomainConstraints.TEAM_LEAD_ID_NOT_BLANK_MESSAGE) String> teamLeadIds
) {
}
