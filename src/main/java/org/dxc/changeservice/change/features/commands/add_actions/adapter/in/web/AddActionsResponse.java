package org.dxc.changeservice.change.features.commands.add_actions.adapter.in.web;

import java.util.List;
import java.util.UUID;

/**
 * HTTP response payload for bulk-created actions.
 *
 * @param actionIds identifiers of the created actions
 * @param actionKeys human-readable business keys of the created actions
 */
public record AddActionsResponse(List<UUID> actionIds, List<String> actionKeys) {
    public AddActionsResponse {
        if (actionIds != null) {
            actionIds = List.copyOf(actionIds);
        }
        if (actionKeys != null) {
            actionKeys = List.copyOf(actionKeys);
        }
    }

    public AddActionsResponse(List<UUID> actionIds) {
        this(actionIds, List.of());
    }
}
