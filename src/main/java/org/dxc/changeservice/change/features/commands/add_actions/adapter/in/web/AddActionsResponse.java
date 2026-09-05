package org.dxc.changeservice.change.features.commands.add_actions.adapter.in.web;

import java.util.List;
import java.util.UUID;

/**
 * HTTP response payload for bulk-created actions.
 *
 * @param actionIds identifiers of the created actions
 */
public record AddActionsResponse(List<UUID> actionIds) {
    public AddActionsResponse {
        if (actionIds != null) {
            actionIds = List.copyOf(actionIds);
        }
    }
}
