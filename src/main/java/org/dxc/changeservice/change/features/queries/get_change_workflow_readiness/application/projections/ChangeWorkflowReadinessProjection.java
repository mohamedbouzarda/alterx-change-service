package org.dxc.changeservice.change.features.queries.get_change_workflow_readiness.application.projections;

import org.dxc.changeservice.change.domain.enums.ChangeStatus;

/**
 * Raw projection representing workflow readiness facts loaded from persistence.
 */
public interface ChangeWorkflowReadinessProjection {
    ChangeStatus getChangeStatus();

    long getActionCount();

    long getReadyForExecutionActionCount();

    long getPendingTeamLeadAssignmentCount();

    long getDoneActionCount();
}
