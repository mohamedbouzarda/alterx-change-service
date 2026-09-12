package org.dxc.changeservice.change.features.commands.replace_team_leads.application;

import java.util.List;
import java.util.UUID;

/**
 * Command payload for replacing multiple rejected team lead assignments in bulk.
 */
public record ReplaceTeamLeadsCommand(
        UUID changeId,
        String changeLeadId,
        UUID actionId,
        List<TeamLeadReplacementCommandItem> replacements
) {
}
