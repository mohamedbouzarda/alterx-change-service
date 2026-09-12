package org.dxc.changeservice.change.features.commands.replace_team_lead.adapter.in.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.dxc.changeservice.change.domain.policy.DomainConstraints;

import java.util.UUID;

/**
 * Web request payload for replacing a single rejected team lead assignment.
 */
public record ReplaceTeamLeadRequest(
        @NotNull(message = DomainConstraints.PREVIOUS_ASSIGNMENT_ID_NOT_NULL_MESSAGE)
        UUID previousAssignmentId,
        @NotBlank(message = DomainConstraints.TEAM_LEAD_ID_NOT_BLANK_MESSAGE)
        String replacementTeamLeadId
) {
}
