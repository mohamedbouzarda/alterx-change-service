package org.dxc.changeservice.change.features.queries.get_change_workflow_readiness.application;

import java.util.Objects;
import java.util.UUID;

/**
 * Query for retrieving workflow readiness projection of a Change.
 *
 * @param changeId identifier of the Change
 */
public record GetChangeWorkflowReadinessQuery(UUID changeId) {
    public GetChangeWorkflowReadinessQuery {
        Objects.requireNonNull(changeId, "Change ID must not be null");
    }
}
