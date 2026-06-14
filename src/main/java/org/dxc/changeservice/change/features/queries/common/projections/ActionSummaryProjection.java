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
    UUID getId();

    String getTitle();

    ActionStatus getStatus();

    UUID getChangeId();

    String getChangeKey();

    String getChangeTitle();

    Instant getCreatedAt();

    long getAssignmentCount();

    long getPendingAssignmentCount();
}