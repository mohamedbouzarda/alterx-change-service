package org.dxc.changeservice.change.features.commands.assign_team_leads.application;

import java.util.List;
import java.util.UUID;

/**
 * Command payload for the bulk assign team leads use case.
 *
 * @param changeId change aggregate identifier
 * @param changeLeadId Change Lead identifier
 * @param actionId action identifier
 * @param teamLeadIds list of Team Lead identifiers to assign
 */
public record AssignTeamLeadsCommand(
        UUID changeId,
        String changeLeadId,
        UUID actionId,
        List<String> teamLeadIds
) {
    public AssignTeamLeadsCommand {
        if (teamLeadIds != null) {
            teamLeadIds = List.copyOf(teamLeadIds);
        }
    }
}
