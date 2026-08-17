package org.dxc.changeservice.change.features.queries.filter_review_assignments.application.port.out;

import java.util.UUID;

/**
 * Read-side port for validating an Action's place in the Change hierarchy.
 */
public interface IActionBelongsToChangeQuery {

    /**
     * Returns whether an Action belongs to an active Change.
     *
     * @param actionId Action identifier
     * @param changeId Change aggregate identifier
     * @return true when the Action belongs to the supplied Change
     */
    boolean existsByIdAndChangeId(UUID actionId, UUID changeId);
}
