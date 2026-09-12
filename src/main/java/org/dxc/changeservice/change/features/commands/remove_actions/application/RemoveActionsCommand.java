package org.dxc.changeservice.change.features.commands.remove_actions.application;

import java.util.List;
import java.util.UUID;

/**
 * Command payload for removing multiple change actions in bulk.
 *
 * @param changeId change aggregate identifier
 * @param changeLeadId authenticated user identifier requesting removal
 * @param actionIds list of action identifiers to remove
 */
public record RemoveActionsCommand(
        UUID changeId,
        String changeLeadId,
        List<UUID> actionIds
) {
}
