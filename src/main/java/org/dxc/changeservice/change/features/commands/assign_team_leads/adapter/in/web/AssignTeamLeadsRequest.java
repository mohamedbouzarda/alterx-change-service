package org.dxc.changeservice.change.features.commands.assign_team_leads.adapter.in.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import org.dxc.changeservice.change.domain.policy.DomainConstraints;

import java.util.List;

/**
 * Inbound adapter request payload for the bulk assign team leads use case.
 *
 * @param teamLeadIds list of Team Lead identifiers to assign
 */
public record AssignTeamLeadsRequest(
        @NotEmpty(message = "You must provide at least one team lead ID.")
        List<@NotBlank(message = DomainConstraints.TEAM_LEAD_ID_NOT_BLANK_MESSAGE) String> teamLeadIds
) {
}
