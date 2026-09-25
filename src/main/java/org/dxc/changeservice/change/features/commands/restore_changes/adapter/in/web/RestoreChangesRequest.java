package org.dxc.changeservice.change.features.commands.restore_changes.adapter.in.web;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

/**
 * HTTP request payload for restoring multiple soft-deleted changes.
 *
 * @param changeIds identifiers of the changes to restore
 */
public record RestoreChangesRequest(
        @NotEmpty(message = "You must provide at least one change ID.")
        List<@NotNull(message = "Change ID must not be null.") UUID> changeIds
) {
}
