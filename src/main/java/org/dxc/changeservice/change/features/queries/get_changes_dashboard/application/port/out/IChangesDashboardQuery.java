package org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.port.out;

import org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.projections.*;

import java.time.Instant;
import java.util.List;

/**
 * Outbound port for retrieving aggregated metrics and recent changes for the dashboard.
 */
public interface IChangesDashboardQuery {

    /**
     * Counts changes grouped by lifecycle status and risk level for the given Change Lead.
     */
    List<ChangeStatusRiskCountProjection> countChangesByStatusAndRisk(String changeLeadId);

    /**
     * Counts active actions grouped by status across non-cancelled changes owned by the given Change Lead.
     */
    List<ActionStatusCountProjection> countActionsByStatus(String changeLeadId);

    /**
     * Counts pending review assignments and changes with pending assignments for the given Change Lead.
     */
    PendingAssignmentsProjection countPendingAssignments(String changeLeadId);

    /**
     * Counts non-cancelled changes owned by the given Change Lead that have at least one active action and all active actions are READY_FOR_EXECUTION.
     */
    long countChangesReadyForExecution(String changeLeadId);

    /**
     * Counts changes owned by the given Change Lead that still await completion: not COMPLETED or CANCELLED,
     * with at least one active action and every active action DONE.
     */
    long countChangesReadyToComplete(String changeLeadId);

    /**
     * Returns the most recent changes owned by the given Change Lead, bounded by limit and ordered by most recent activity descending.
     */
    List<DashboardRecentChangeProjection> findRecentChanges(String changeLeadId, int limit);

    /**
     * Returns the creation instants of the changes owned by the given Change Lead created at or after {@code since}.
     * The set is naturally bounded by the reporting window and is bucketed into weeks by the caller.
     */
    List<Instant> findCreationInstantsSince(String changeLeadId, Instant since);
}
