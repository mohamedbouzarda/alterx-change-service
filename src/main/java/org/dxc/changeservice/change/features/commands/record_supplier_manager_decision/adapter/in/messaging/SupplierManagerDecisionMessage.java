package org.dxc.changeservice.change.features.commands.record_supplier_manager_decision.adapter.in.messaging;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.dxc.changeservice.change.domain.policy.DomainConstraints;

/**
 * Inbound adapter that triggers the supplier manager decision message use case.
 *
 * @param eventId integration event identifier
 * @param changeId change aggregate identifier
 * @param decision recorded review decision
 * @param justification decision justification text
 * @author SAADEN Yassin
 *
 */
public record SupplierManagerDecisionMessage(
        @NotNull(message = "Supplier decision event ID must not be null.")
        @NotBlank(message = "Supplier decision event ID must not be blank.")
        String eventId,
        @NotNull(message = DomainConstraints.CHANGE_ID_NOT_NULL_MESSAGE)
        @NotBlank(message = DomainConstraints.CHANGE_ID_NOT_BLANK_MESSAGE)
        String changeId,
        @NotNull(message = DomainConstraints.DECISION_NOT_NULL_MESSAGE)
        @NotBlank(message = DomainConstraints.DECISION_NOT_BLANK_MESSAGE)
        String decision,
        @NotNull(message = DomainConstraints.JUSTIFICATION_NOT_NULL_MESSAGE)
        @NotBlank(message = DomainConstraints.JUSTIFICATION_NOT_BLANK_MESSAGE)
        String justification
) {
}
