package org.dxc.changeservice.change.features.commands.assign_team_lead.adapter.in.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.dxc.changeservice.change.domain.policy.DomainConstraints;

/**
 * Inbound adapter that triggers the assign team lead request use case.
 *
 * @param teamLeadId Team Lead identifier
 * @author SAADEN Yassin
 *
 */
public record AssignTeamLeadRequest(
        @NotNull(message = DomainConstraints.TEAM_LEAD_ID_NOT_NULL_MESSAGE)
        @NotBlank(message = DomainConstraints.TEAM_LEAD_ID_NOT_BLANK_MESSAGE)
        String teamLeadId
) {
}
