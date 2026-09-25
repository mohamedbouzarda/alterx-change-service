package org.dxc.changeservice.change.features.commands.add_actions.application;

import java.util.List;
import java.util.UUID;

/**
 * Result of creating multiple actions in bulk.
 *
 * @param actionIds identifiers of the created actions
 * @param actionKeys human-readable business keys of the created actions
 */
public record AddActionsResult(List<UUID> actionIds, List<String> actionKeys) {
    public AddActionsResult {
        if (actionIds != null) {
            actionIds = List.copyOf(actionIds);
        }
        if (actionKeys != null) {
            actionKeys = List.copyOf(actionKeys);
        }
    }
}
