package org.dxc.changeservice.change.features.commands.restore_change.adapter.in.web;

import java.util.UUID;

/**
 * HTTP response payload for a restored change.
 *
 * @param changeId identifier of the restored change
 */
public record RestoreChangeResponse(UUID changeId) {
}
