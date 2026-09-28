package org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.port.out;

import org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.projections.*;

import java.util.List;

/**
 * Outbound port for retrieving aggregated metrics and recent changes for the dashboard.
 */
public interface IChangesDashboardQuery {

    /**
     * Counts changes grouped by status for the given Change Lead.
     */
    List<ChangeStatusCountProjection> countChangesByStatus(String changeLeadId);

    /**
     * Counts changes grouped by risk level for the given Change Lead.
     */
    List<ChangeRiskLevelCountProjection> countChangesByRiskLevel(String changeLeadId);

    /**
     * Counts active actions grouped by status across changes owned by the given Change Lead.
     */
    List<ActionStatusCountProjection> countActionsByStatus(String changeLeadId);

    /**
     * Counts pending review assignments and changes with pending assignments for the given Change Lead.
     */
    PendingAssignmentsProjection countPendingAssignments(String changeLeadId);

    /**
     * Counts changes owned by the given Change Lead that have at least one active action and all active actions are READY_FOR_EXECUTION.
     */
    long countChangesReadyForExecution(String changeLeadId);

    /**
     * Counts changes owned by the given Change Lead that have at least one active action and all active actions are DONE.
     */
    long countChangesWithAllActionsDone(String changeLeadId);

    /**
     * Returns the most recent changes owned by the given Change Lead, bounded by limit and ordered by createdAt descending.
     */
    List<DashboardRecentChangeProjection> findRecentChanges(String changeLeadId, int limit);
}
