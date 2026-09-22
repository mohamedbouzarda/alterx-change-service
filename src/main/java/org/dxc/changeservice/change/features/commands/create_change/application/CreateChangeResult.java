package org.dxc.changeservice.change.features.commands.create_change.application;

import java.util.UUID;

/**
 * Identifiers assigned to a newly created Change.
 *
 * @param changeId aggregate identifier used by command endpoints
 * @param changeKey human-readable business identifier used by canonical UI routes
 */
public record CreateChangeResult(UUID changeId, String changeKey) {
}
