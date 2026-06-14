package org.dxc.changeservice.change.features.commands.submit_to_supplier_manager.application;

import java.util.UUID;

/**
 * Command payload for the submit to supplier manager use case.
 *
 * @param changeId change aggregate identifier
 * @param changeLeadId Change Lead identifier
 * @author SAADEN Yassin
 *
 */
public record SubmitToSupplierManagerCommand(
        UUID changeId,
        String changeLeadId
) {
}
