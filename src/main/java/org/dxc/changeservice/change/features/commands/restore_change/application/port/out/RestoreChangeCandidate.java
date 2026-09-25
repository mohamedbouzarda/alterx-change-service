package org.dxc.changeservice.change.features.commands.restore_change.application.port.out;

import java.util.UUID;

/**
 * Minimal persisted data required by the restore Change use case.
 */
public record RestoreChangeCandidate(UUID changeId, String changeKey, String changeLeadId) {
}
