package org.dxc.changeservice.change.features.commands.record_team_lead_decision.adapter.in.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;

/**
 * Inbound adapter that triggers the record team lead decision request use case.
 *
 * @param decision recorded review decision
 * @param justification decision justification text
 * @author SAADEN Yassin
 *
 */
public record RecordTeamLeadDecisionRequest(
        @NotNull(message = DomainConstraints.DECISION_NOT_NULL_MESSAGE)
        ReviewDecision decision,
        @NotNull(message = DomainConstraints.JUSTIFICATION_NOT_NULL_MESSAGE)
        @NotBlank(message = DomainConstraints.JUSTIFICATION_NOT_BLANK_MESSAGE)
        String justification
) {
}