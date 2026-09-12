package org.dxc.changeservice.change.features.commands.replace_team_lead.application;

import java.util.UUID;

/**
 * Command payload for replacing a single rejected team lead assignment.
 */
public record ReplaceTeamLeadCommand(
        UUID changeId,
        String changeLeadId,
        UUID actionId,
        UUID previousAssignmentId,
        String replacementTeamLeadId
) {
}
