package org.dxc.changeservice.change.features.commands.unassign_team_lead.adapter.in.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import org.dxc.changeservice.change.domain.policy.DomainConstraints;

/**
 * Inbound adapter request payload for unassigning pending team lead.
 *
 * @param teamLeadId Team Lead identifiers to unassign
 */
public record UnassignTeamLeadRequest(
        @NotEmpty(message = "You must provide at least one team lead ID.")
        @NotBlank(message = DomainConstraints.TEAM_LEAD_ID_NOT_BLANK_MESSAGE)
        String teamLeadId
) {
}
