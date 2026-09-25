package org.dxc.changeservice.change.features.commands.restore_changes.application.port.out;

import java.util.UUID;

/**
 * Flat persistence result required to authorize and publish a bulk restoration.
 *
 * @param changeId Change aggregate identifier
 * @param changeKey Change business key
 * @param changeLeadId owner Change Lead identifier
 */
public record RestoreChangesCandidate(UUID changeId, String changeKey, String changeLeadId) {
}
