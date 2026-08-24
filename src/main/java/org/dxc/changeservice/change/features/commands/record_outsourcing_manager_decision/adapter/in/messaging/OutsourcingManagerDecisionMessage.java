package org.dxc.changeservice.change.features.commands.record_outsourcing_manager_decision.adapter.in.messaging;

import jakarta.validation.constraints.NotBlank;
import org.dxc.changeservice.change.domain.policy.DomainConstraints;

/**
 * Inbound adapter that triggers the outsourcing manager decision message use case.
 *
 * @param eventId integration event identifier
 * @param changeId change aggregate identifier
 * @param decision recorded review decision
 * @param justification decision justification text
 *
 */
public record OutsourcingManagerDecisionMessage(
        @NotBlank(message = "Outsourcing decision event ID must not be blank.")
        String eventId,
        @NotBlank(message = DomainConstraints.CHANGE_ID_NOT_BLANK_MESSAGE)
        String changeId,
        @NotBlank(message = DomainConstraints.DECISION_NOT_BLANK_MESSAGE)
        String decision,
        @NotBlank(message = DomainConstraints.JUSTIFICATION_NOT_BLANK_MESSAGE)
        String justification
) {
}
