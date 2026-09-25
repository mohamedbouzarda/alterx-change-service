package org.dxc.changeservice.change.features.queries.get_action_by_id.application.projections;

import org.dxc.changeservice.change.domain.enums.ActionStatus;

import java.time.Instant;
import java.util.UUID;

/**
 * Flat read projection for one Action and its review-assignment counts.
 */
public interface ActionDetailProjection {
    UUID getId();

    String getKey();

    String getTitle();

    String getDescription();

    String getRollbackPlan();

    ActionStatus getStatus();

    Instant getCreatedAt();

    long getAssignmentCount();

    long getPendingAssignmentCount();

    long getApprovedCount();

    long getReworkRequestedCount();

    long getReplacementRequiredCount();
}
