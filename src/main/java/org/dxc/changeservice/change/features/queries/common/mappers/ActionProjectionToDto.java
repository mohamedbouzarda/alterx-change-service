package org.dxc.changeservice.change.features.queries.common.mappers;

import org.dxc.changeservice.change.features.queries.common.dtos.ActionSummaryResponse;
import org.dxc.changeservice.change.features.queries.common.projections.ActionSummaryProjection;

/**
 * Mapper used by feature queries to build DTO responses.
 *
 * @author SAADEN Yassin
 */
public class ActionProjectionToDto {

    private ActionProjectionToDto() {
    }

    // -------------------------------------------------------------------------
    // From projection (list endpoints — avoids loading full object graph)
    // -------------------------------------------------------------------------
    /**
     * Maps the projection to a summary response.
     *
     * @param projection query projection
     * @return the converted
     */
    public static ActionSummaryResponse toSummaryResponse(ActionSummaryProjection projection) {
        return new ActionSummaryResponse(
                projection.getId(),
                projection.getTitle(),
                projection.getStatus().name(),
                projection.getChangeId(),
                projection.getChangeKey(),
                projection.getChangeTitle(),
                projection.getCreatedAt(),
                projection.getAssignmentCount(),
                projection.getPendingAssignmentCount(),
                projection.getApprovedCount(),
                projection.getReworkRequestedCount(),
                projection.getReplacementRequiredCount()
        );
    }
}
