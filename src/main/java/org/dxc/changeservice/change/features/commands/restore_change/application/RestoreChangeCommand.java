package org.dxc.changeservice.change.features.commands.restore_change.application;

import java.util.UUID;

/**
 * Command payload for the restore change use case.
 *
 * @author SAADEN Yassin
 */
public record RestoreChangeCommand(
        UUID changeId,
        String restoredByChangeLeadId
) {
}
