package org.dxc.changeservice.change.features.queries.get_change_workflow_readiness.application.dtos;

import org.dxc.changeservice.change.domain.enums.ChangeStatus;

/**
 * Read-only workflow readiness projection response.
 *
 * @param changeStatus current lifecycle status of the Change
 * @param actionCount total number of active actions in the Change
 * @param readyForExecutionActionCount number of active actions in READY_FOR_EXECUTION status
 * @param pendingTeamLeadAssignmentCount number of active assignments still pending review
 * @param doneActionCount number of active actions in DONE status
 * @param allActionsReadyForExecution whether all actions are ready for execution (false when actionCount is 0)
 * @param hasPendingTeamLeadAssignments whether there are pending team lead assignments
 * @param allActionsDone whether all actions are done (false when actionCount is 0)
 */
public record ChangeWorkflowReadinessResponse(
        String changeStatus,
        long actionCount,
        long readyForExecutionActionCount,
        long pendingTeamLeadAssignmentCount,
        long doneActionCount,
        boolean allActionsReadyForExecution,
        boolean hasPendingTeamLeadAssignments,
        boolean allActionsDone
) {
    public ChangeWorkflowReadinessResponse(
            ChangeStatus changeStatus,
            long actionCount,
            long readyForExecutionActionCount,
            long pendingTeamLeadAssignmentCount,
            long doneActionCount,
            boolean allActionsReadyForExecution,
            boolean hasPendingTeamLeadAssignments,
            boolean allActionsDone
    ) {
        this(
                changeStatus != null ? changeStatus.name() : null,
                actionCount,
                readyForExecutionActionCount,
                pendingTeamLeadAssignmentCount,
                doneActionCount,
                allActionsReadyForExecution,
                hasPendingTeamLeadAssignments,
                allActionsDone
        );
    }
}
