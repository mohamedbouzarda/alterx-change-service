package org.dxc.changeservice.change.features.queries.filter_review_assignments.application.mappers;

import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.dtos.ReviewAssignmentSummaryResponse;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.projections.ReviewAssignmentSummaryProjection;

/**
 * Mapper used by feature queries to build DTO responses.
 *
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
     * @return mapped target representation
     */
    public static ReviewAssignmentSummaryResponse toSummaryResponse(
            ReviewAssignmentSummaryProjection projection) {
        return new ReviewAssignmentSummaryResponse(
                projection.getId(),
                projection.getPreviousAssignmentId(),
                projection.getActive(),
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
