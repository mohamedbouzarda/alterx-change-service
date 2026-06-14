package org.dxc.changeservice.change.features.commands.record_supplier_manager_decision.application;

import org.dxc.changeservice.change.domain.enums.ReviewDecision;

import java.util.UUID;

/**
 * Command payload for the record supplier manager decision use case.
 *
 * @author SAADEN Yassin
 */
public record RecordSupplierManagerDecisionCommand(
        UUID changeId,
        ReviewDecision decision,
        String justification
) {
}
