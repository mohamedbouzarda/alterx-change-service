package org.dxc.changeservice.change.features.commands.restore_changes.adapter.in.web;

import java.util.List;
import java.util.UUID;

/**
 * HTTP response payload for restored changes.
 *
 * @param changeIds identifiers of the restored changes
 */
public record RestoreChangesResponse(List<UUID> changeIds) {
}
