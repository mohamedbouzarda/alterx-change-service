package org.dxc.changeservice.change.features.commands.restore_change.application.port.out;

import java.util.Optional;
import java.util.UUID;

/**
 * Outbound persistence contract for restoring one Change.
 */
public interface IRestoreChange {
    Optional<RestoreChangeCandidate> findRestorableById(UUID changeId);

    void restoreById(UUID changeId);
}
