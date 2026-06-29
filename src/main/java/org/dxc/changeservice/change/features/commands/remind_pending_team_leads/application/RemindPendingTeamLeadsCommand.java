package org.dxc.changeservice.change.features.commands.remind_pending_team_leads.application;

import java.util.UUID;

/**
 * Command payload for the remind pending Team Leads use case.
 *
 * @param changeId change aggregate identifier
 * @param changeLeadId Change Lead identifier
 * @author SAADEN Yassin
 *
 */
public record RemindPendingTeamLeadsCommand(
        UUID changeId,
        String changeLeadId
) {
}
