package org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.dtos;

/**
 * Aggregated review-workflow readiness metrics for the Changes dashboard.
 *
 * <p>Cancelled changes are ignored: nothing is pending or ready on a change that can no longer proceed.
 * Action distributions are exposed once, by {@link ChangesDashboardResponse#actionsByStatus()}.</p>
 *
 * @param changesWithPendingTeamLeadAssignments number of changes with at least one active pending team lead assignment
 * @param pendingTeamLeadAssignments total number of active pending review assignments
 * @param changesReadyForExecution number of changes where actionCount > 0 and all actions are READY_FOR_EXECUTION
 * @param changesReadyToComplete number of not-yet-completed changes where actionCount > 0 and all actions are DONE, i.e. awaiting the Change Lead's completion
 */
public record DashboardWorkflowResponse(
        long changesWithPendingTeamLeadAssignments,
        long pendingTeamLeadAssignments,
        long changesReadyForExecution,
        long changesReadyToComplete
) {
}
