package org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.projections;

/**
 * Projection for pending review assignment aggregates.
 */
public interface PendingAssignmentsProjection {
    long getChangesWithPending();

    long getPendingAssignments();
}
