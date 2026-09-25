package org.dxc.changeservice.change.features.commands.add_action.application;

import java.util.UUID;

/**
 * Identifiers assigned to a newly created Action.
 *
 * @param actionId identifier used by command endpoints
 * @param actionKey human-readable business key (e.g. CHG-YYYYMM-NNNN-ACT-1)
 */
public record AddActionResult(UUID actionId, String actionKey) {
}
