package org.dxc.changeservice.change.features.commands.restore_changes.application;

import java.util.List;
import java.util.UUID;

/**
 * Command payload for restoring multiple soft-deleted changes.
 *
 * @param changeIds identifiers of the changes to restore
 * @param restoredByChangeLeadId Change Lead requesting the restoration
 */
public record RestoreChangesCommand(
        List<UUID> changeIds,
        String restoredByChangeLeadId
) {
}
