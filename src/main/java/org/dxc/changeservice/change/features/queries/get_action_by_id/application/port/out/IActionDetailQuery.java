package org.dxc.changeservice.change.features.queries.get_action_by_id.application.port.out;

import org.dxc.changeservice.change.features.queries.get_action_by_id.application.projections.ActionDetailProjection;

import java.util.Optional;
import java.util.UUID;

/**
 * Read-side port for retrieving one Action within its parent Change.
 */
public interface IActionDetailQuery {

    /**
     * Finds an active Action belonging to an active Change.
     *
     * @param changeId parent Change identifier
     * @param actionId Action identifier
     * @return the Action projection when the hierarchy exists
     */
    Optional<ActionDetailProjection> findByIdAndChangeId(UUID changeId, UUID actionId);
}
