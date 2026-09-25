package org.dxc.changeservice.change.features.queries.get_action_by_id.application.mappers;

import org.dxc.changeservice.change.features.queries.get_action_by_id.application.dtos.ActionDetailResponse;
import org.dxc.changeservice.change.features.queries.get_action_by_id.application.projections.ActionDetailProjection;

/**
 * Maps the Action detail projection owned by the get-action-by-id feature.
 */
public class ActionDetailProjectionToDto {

    private ActionDetailProjectionToDto() {
    }

    /**
     * Maps a bounded Action detail projection to its response.
     *
     * @param projection query projection
     * @return Action detail response
     */
    public static ActionDetailResponse toDetailResponse(ActionDetailProjection projection) {
        return new ActionDetailResponse(
                projection.getId(),
                projection.getKey(),
                projection.getTitle(),
                projection.getDescription(),
                projection.getRollbackPlan(),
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
