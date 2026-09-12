package org.dxc.changeservice.change.features.commands.replace_team_leads.application;

import java.util.UUID;

/**
 * Command item representing a single replacement within a bulk replacement command.
 */
public record TeamLeadReplacementCommandItem(
        UUID previousAssignmentId,
        String replacementTeamLeadId
) {
}
