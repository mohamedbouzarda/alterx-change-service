package org.dxc.changeservice.change.features.commands.record_outsourcing_manager_decision.application;

import org.dxc.changeservice.change.domain.enums.ReviewDecision;

import java.util.UUID;

/**
 * Command payload for the record outsourcing manager decision use case.
 *
 * @param changeId change aggregate identifier
 * @param decision recorded review decision
 * @param justification decision justification text
 * @author SAADEN Yassin
 *
 */
public record RecordOutsourcingManagerDecisionCommand(
        UUID changeId,
        ReviewDecision decision,
        String justification
) {
}
