package org.dxc.changeservice.change.features.queries.get_change_workflow_readiness.application.port.out;

import org.dxc.changeservice.change.features.queries.get_change_workflow_readiness.application.projections.ChangeWorkflowReadinessProjection;

import java.util.Optional;
import java.util.UUID;

/**
 * Outbound port for retrieving workflow readiness projection data.
 */
public interface IChangeWorkflowReadinessQuery {

    /**
     * Finds the workflow readiness projection for a given Change.
     *
     * @param changeId Change identifier
     * @return workflow readiness projection if the Change exists and is not deleted
     */
    Optional<ChangeWorkflowReadinessProjection> findByChangeId(UUID changeId);
}
