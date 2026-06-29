package org.dxc.changeservice.change.features.commands.assign_team_lead.adapter.in.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.dxc.changeservice.change.domain.policy.DomainConstraints;

import java.util.UUID;

/**
 * Inbound adapter that triggers the assign team lead request use case.
 *
 * @param teamLeadId Team Lead identifier
 * @param previousAssignmentId rejected assignment to replace, or {@code null} for an initial assignment
 * @author SAADEN Yassin
 *
 */
public record AssignTeamLeadRequest(
        @NotNull(message = DomainConstraints.TEAM_LEAD_ID_NOT_NULL_MESSAGE)
        @NotBlank(message = DomainConstraints.TEAM_LEAD_ID_NOT_BLANK_MESSAGE)
        String teamLeadId,
        UUID previousAssignmentId
) {

    /** Creates a request for an initial assignment. */
    public AssignTeamLeadRequest(String teamLeadId) {
        this(teamLeadId, null);
    }
}
