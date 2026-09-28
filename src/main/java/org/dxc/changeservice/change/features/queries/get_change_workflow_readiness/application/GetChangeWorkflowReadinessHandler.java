package org.dxc.changeservice.change.features.queries.get_change_workflow_readiness.application;

import org.dxc.changeservice.change.features.queries.get_change_workflow_readiness.application.dtos.ChangeWorkflowReadinessResponse;
import org.dxc.changeservice.change.features.queries.get_change_workflow_readiness.application.port.in.IGetChangeWorkflowReadinessHandler;
import org.dxc.changeservice.change.features.queries.get_change_workflow_readiness.application.port.out.IChangeWorkflowReadinessQuery;
import org.dxc.changeservice.change.features.queries.get_change_workflow_readiness.application.projections.ChangeWorkflowReadinessProjection;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;

/**
 * Application query handler computing workflow readiness facts for a Change.
 */
public class GetChangeWorkflowReadinessHandler implements IGetChangeWorkflowReadinessHandler {

    private final IChangeWorkflowReadinessQuery workflowReadinessQuery;

    public GetChangeWorkflowReadinessHandler(IChangeWorkflowReadinessQuery workflowReadinessQuery) {
        this.workflowReadinessQuery = workflowReadinessQuery;
    }

    @Override
    public ChangeWorkflowReadinessResponse handle(GetChangeWorkflowReadinessQuery query) {
        ChangeWorkflowReadinessProjection projection = workflowReadinessQuery.findByChangeId(query.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", query.changeId()));

        long actionCount = projection.getActionCount();
        long readyForExecutionActionCount = projection.getReadyForExecutionActionCount();
        long pendingTeamLeadAssignmentCount = projection.getPendingTeamLeadAssignmentCount();
        long doneActionCount = projection.getDoneActionCount();

        boolean allActionsReadyForExecution = actionCount > 0 && actionCount == readyForExecutionActionCount;
        boolean hasPendingTeamLeadAssignments = pendingTeamLeadAssignmentCount > 0;
        boolean allActionsDone = actionCount > 0 && actionCount == doneActionCount;

        return new ChangeWorkflowReadinessResponse(
                projection.getChangeStatus(),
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
