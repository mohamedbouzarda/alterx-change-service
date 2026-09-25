package org.dxc.changeservice.change.features.commands.restore_changes.application.port.out;

import java.util.List;
import java.util.UUID;

/**
 * Outbound persistence contract for restoring multiple Changes.
 */
public interface IRestoreChanges {
    List<RestoreChangesCandidate> findRestorablesByIds(List<UUID> changeIds);

    void restoreByIds(List<UUID> changeIds);
}
