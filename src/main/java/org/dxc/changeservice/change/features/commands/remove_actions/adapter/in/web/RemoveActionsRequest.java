package org.dxc.changeservice.change.features.commands.remove_actions.adapter.in.web;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

/**
 * Inbound adapter request payload for removing change actions in bulk.
 *
 * @param actionIds list of action identifiers to remove
 */
public record RemoveActionsRequest(
        @NotEmpty(message = "You must provide at least one action ID.")
        List<@NotNull(message = "Action ID must not be null.") UUID> actionIds
) {
}
