package org.dxc.changeservice.change.features.commands.restore_change.application;

import java.util.UUID;

/**
 * Command payload for the restore change use case.
 *
 * @param changeId change aggregate identifier
 * @param restoredByChangeLeadId Change Lead identifier that restored the change
 * @author SAADEN Yassin
 *
 */
public record RestoreChangeCommand(
        UUID changeId,
        String restoredByChangeLeadId
) {
}
