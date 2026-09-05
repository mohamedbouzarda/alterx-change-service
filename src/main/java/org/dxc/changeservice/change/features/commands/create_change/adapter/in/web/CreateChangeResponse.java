package org.dxc.changeservice.change.features.commands.create_change.adapter.in.web;

import java.util.UUID;

/**
 * HTTP response payload for a created change.
 *
 * @param changeId identifier of the created change
 */
public record CreateChangeResponse(UUID changeId) {
}
