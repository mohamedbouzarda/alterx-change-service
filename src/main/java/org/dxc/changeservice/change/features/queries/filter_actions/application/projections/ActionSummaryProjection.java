package org.dxc.changeservice.change.features.queries.filter_actions.application.projections;

import org.dxc.changeservice.change.domain.enums.ActionStatus;

import java.time.Instant;
import java.util.UUID;

/**
 * Read-model projection used by the action summary query feature.
 *
 */
public interface ActionSummaryProjection {
    /**
     * Returns the action identifier.
     *
     * @return action identifier
     */
    UUID getId();

    /**
     * Returns the human-readable action business key.
     *
     * @return action business key
     */
    String getKey();

    /**
     * Returns the action title.
     *
     * @return action title
     */
    String getTitle();

    /**
     * Returns the action lifecycle status.
     *
     * @return action status
     */
    ActionStatus getStatus();

    /**
     * Returns when the action was created.
     *
     * @return creation timestamp
     */
    Instant getCreatedAt();

    /**
     * Returns the total number of assignments for the action.
     *
     * @return assignment count
     */
    long getAssignmentCount();

    /**
     * Returns the number of currently pending assignments for the action.
     *
     * @return pending assignment count
     */
    long getPendingAssignmentCount();

    long getApprovedCount();

    long getReworkRequestedCount();

    long getReplacementRequiredCount();

}
