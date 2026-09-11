package org.dxc.changeservice.change.features.commands.unassign_team_lead.application;

import java.util.UUID;

/**
 * Command payload for the unassign team lead use case (rollback of pending assignment).
 *
 * @param changeId     change aggregate identifier
 * @param changeLeadId Change Lead identifier
 * @param actionId     action identifier
 * @param teamLeadId   Team Lead identifier to unassign
 */
public record UnassignTeamLeadCommand(
        UUID changeId,
        String changeLeadId,
        UUID actionId,
        String teamLeadId
) {
}
