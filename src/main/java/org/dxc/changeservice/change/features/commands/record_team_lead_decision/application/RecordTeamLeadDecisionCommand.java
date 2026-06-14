package org.dxc.changeservice.change.features.commands.record_team_lead_decision.application;

import org.dxc.changeservice.change.domain.enums.ReviewDecision;

import java.util.UUID;

/**
 * Command payload for the record team lead decision use case.
 *
 * @author SAADEN Yassin
 */
public record RecordTeamLeadDecisionCommand(
        UUID changeId,
        UUID actionId,
        String teamLeadId,
        ReviewDecision decision,
        String justification
) {
}
