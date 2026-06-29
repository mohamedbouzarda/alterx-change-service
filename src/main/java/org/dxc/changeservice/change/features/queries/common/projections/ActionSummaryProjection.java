package org.dxc.changeservice.change.features.queries.common.projections;

import org.dxc.changeservice.change.domain.enums.ActionStatus;

import java.time.Instant;
import java.util.UUID;

/**
 * Read-model projection used by the action summary query feature.
 *
 * @author SAADEN Yassin
 */
public interface ActionSummaryProjection {
    /**
     * Returns the action identifier.
     *
     * @return action identifier
     */
    UUID getId();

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
     * Returns the parent change identifier.
     *
     * @return change identifier
     */
    UUID getChangeId();

    /**
     * Returns the parent change business key.
     *
     * @return change key
     */
    String getChangeKey();

    /**
     * Returns the parent change title.
     *
     * @return change title
     */
    String getChangeTitle();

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
