package org.dxc.changeservice.change.features.commands.unassign_team_leads.application;

import java.util.List;
import java.util.UUID;

/**
 * Command payload for the unassign team leads use case (rollback of pending assignments).
 *
 * @param changeId change aggregate identifier
 * @param changeLeadId Change Lead identifier
 * @param actionId action identifier
 * @param teamLeadIds list of Team Lead identifiers to unassign
 */
public record UnassignTeamLeadsCommand(
        UUID changeId,
        String changeLeadId,
        UUID actionId,
        List<String> teamLeadIds
) {
    public UnassignTeamLeadsCommand {
        if (teamLeadIds != null) {
            teamLeadIds = List.copyOf(teamLeadIds);
        }
    }
}
