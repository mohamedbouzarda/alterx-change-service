package org.dxc.changeservice.change.features.commands.record_team_lead_decision.application;

import org.dxc.changeservice.change.domain.enums.ReviewDecision;

import java.util.UUID;

/**
 * Command payload for the record team lead decision use case.
 *
 * @param changeId change aggregate identifier
 * @param actionId action identifier
 * @param teamLeadId Team Lead identifier
 * @param decision recorded review decision
 * @param justification decision justification text
 * @author SAADEN Yassin
 *
 */
public record RecordTeamLeadDecisionCommand(
        UUID changeId,
        UUID actionId,
        String teamLeadId,
        ReviewDecision decision,
        String justification
) {
}
