package org.dxc.changeservice.change.features.queries.filter_actions.application.mappers;

import org.dxc.changeservice.change.features.queries.filter_actions.application.dtos.ActionSummaryResponse;
import org.dxc.changeservice.change.features.queries.filter_actions.application.projections.ActionSummaryProjection;

/**
 * Maps the Action summary projection owned by the filter-actions feature.
 */
public final class ActionSummaryProjectionToDto {

    private ActionSummaryProjectionToDto() {
    }

    public static ActionSummaryResponse toResponse(ActionSummaryProjection projection) {
        return new ActionSummaryResponse(
                projection.getId(),
                projection.getKey(),
                projection.getTitle(),
                projection.getStatus().name(),
                projection.getCreatedAt(),
                projection.getAssignmentCount(),
                projection.getPendingAssignmentCount(),
                projection.getApprovedCount(),
                projection.getReworkRequestedCount(),
                projection.getReplacementRequiredCount()
        );
    }
}
