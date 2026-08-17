package org.dxc.changeservice.change.features.queries.get_action_by_id.application;

import java.util.UUID;

/**
 * Query for one Action in a Change hierarchy.
 *
 * @param changeId parent Change identifier
 * @param actionId Action identifier
 */
public record GetActionByIdQuery(UUID changeId, UUID actionId) {
}
