package org.dxc.changeservice.change.features.queries.common.mappers;

import org.dxc.changeservice.change.features.queries.common.dtos.ReviewAssignmentSummaryResponse;
import org.dxc.changeservice.change.features.queries.common.projections.ReviewAssignmentSummaryProjection;

/**
 * Mapper used by feature queries to build DTO responses.
 *
 * @author SAADEN Yassin
 */
public class ReviewAssignmentProjectionToDto {

    private ReviewAssignmentProjectionToDto() {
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
    public static ReviewAssignmentSummaryResponse toSummaryResponse(
            ReviewAssignmentSummaryProjection projection) {
        return new ReviewAssignmentSummaryResponse(
                projection.getId(),
                projection.getPreviousAssignmentId(),
                projection.getActive(),
                projection.getActionId(),
                projection.getActionTitle(),
                projection.getChangeId(),
                projection.getChangeKey(),
                projection.getTeamLeadId(),
                projection.getAssignedAt(),
                projection.getReviewDecision() != null
                        ? projection.getReviewDecision().name() : null,
                projection.getReviewedAt(),
                projection.getJustification(),
                projection.getReviewDecision() == null
        );
    }
}
