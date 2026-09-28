package org.dxc.changeservice.change.features.queries.get_change_workflow_readiness.application.port.in;

import org.dxc.changeservice.change.features.queries.get_change_workflow_readiness.application.GetChangeWorkflowReadinessQuery;
import org.dxc.changeservice.change.features.queries.get_change_workflow_readiness.application.dtos.ChangeWorkflowReadinessResponse;
import org.dxc.changeservice.shared.application.ports.in.IReturnQueryHandler;

/**
 * Inbound port for querying the workflow readiness projection of a Change.
 */
public interface IGetChangeWorkflowReadinessHandler
        extends IReturnQueryHandler<ChangeWorkflowReadinessResponse, GetChangeWorkflowReadinessQuery> {
}
