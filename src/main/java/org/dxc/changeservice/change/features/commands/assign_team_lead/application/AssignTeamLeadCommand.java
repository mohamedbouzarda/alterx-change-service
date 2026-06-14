package org.dxc.changeservice.change.features.commands.assign_team_lead.application;

import java.util.UUID;

/**
 * Command payload for the assign team lead use case.
 *
 * @author SAADEN Yassin
 */
public record AssignTeamLeadCommand(
        UUID changeId,
        String changeLeadId,
        UUID actionId,
        String teamLeadId) {
}
