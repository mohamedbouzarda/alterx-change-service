package org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.dtos;

/**
 * Aggregated workflow progress metrics for the Changes dashboard.
 *
 * @param changesWithPendingTeamLeadAssignments number of changes with at least one active pending team lead assignment
 * @param pendingTeamLeadAssignments total number of active pending review assignments
 * @param changesReadyForExecution number of changes where actionCount > 0 and all actions are READY_FOR_EXECUTION
 * @param changesWithAllActionsDone number of changes where actionCount > 0 and all actions are DONE
 * @param actionsReadyForExecution total actions with READY_FOR_EXECUTION status
 * @param actionsInProgress total actions with IN_PROGRESS status
 * @param actionsDone total actions with DONE status
 */
public record DashboardWorkflowResponse(
        long changesWithPendingTeamLeadAssignments,
        long pendingTeamLeadAssignments,
        long changesReadyForExecution,
        long changesWithAllActionsDone,
        long actionsReadyForExecution,
        long actionsInProgress,
        long actionsDone
) {
}
