package org.dxc.changeservice.change.features.commands.restore_change.adapter.in.web;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * HTTP request payload for restoring soft-deleted change.
 *
 * @param changeId identifier of the change to restore
 */
public record RestoreChangeRequest(
        @NotNull(message = "Change ID must not be null.")
        UUID changeId
) {
}
