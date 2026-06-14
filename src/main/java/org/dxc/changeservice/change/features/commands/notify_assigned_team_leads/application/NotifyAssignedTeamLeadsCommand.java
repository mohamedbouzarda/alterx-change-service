package org.dxc.changeservice.change.features.commands.notify_assigned_team_leads.application;

import java.util.UUID;

/**
 * Command payload for the notify assigned team leads use case.
 *
 * @param changeId change aggregate identifier
 * @param changeLeadId Change Lead identifier
 * @author SAADEN Yassin
 *
 */
public record NotifyAssignedTeamLeadsCommand(
        UUID changeId,
        String changeLeadId
) {
}
