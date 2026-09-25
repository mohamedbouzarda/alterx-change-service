package org.dxc.changeservice.change.features.commands.add_action.adapter.in.web;

import java.util.UUID;

/**
 * HTTP response payload for a created action.
 *
 * @param actionId identifier of the created action
 * @param actionKey human-readable business key of the created action
 */
public record AddActionResponse(UUID actionId, String actionKey) {
    public AddActionResponse(UUID actionId) {
        this(actionId, null);
    }
}
