package org.dxc.changeservice.change.features.commands.assign_team_lead.application;

import java.util.UUID;

/**
 * Command payload for the assign team lead use case.
 *
 * @param changeId change aggregate identifier
 * @param changeLeadId Change Lead identifier
 * @param actionId action identifier
 * @param teamLeadId Team Lead identifier
 * @param previousAssignmentId rejected assignment to replace, or {@code null} for an initial assignment
 * @author SAADEN Yassin
 *
 */
public record AssignTeamLeadCommand(
        UUID changeId,
        String changeLeadId,
        UUID actionId,
        String teamLeadId,
        UUID previousAssignmentId) {

    /** Creates a command for an initial assignment. */
    public AssignTeamLeadCommand(UUID changeId,
                                 String changeLeadId,
                                 UUID actionId,
                                 String teamLeadId) {
        this(changeId, changeLeadId, actionId, teamLeadId, null);
    }
}
