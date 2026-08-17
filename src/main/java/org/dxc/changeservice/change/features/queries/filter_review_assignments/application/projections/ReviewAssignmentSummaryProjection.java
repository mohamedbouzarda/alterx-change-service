package org.dxc.changeservice.change.features.queries.filter_review_assignments.application.projections;

import org.dxc.changeservice.change.domain.enums.ReviewDecision;

import java.time.Instant;
import java.util.UUID;

/**
 * Flat projection for paginated ReviewAssignment queries scoped to one Action.
 *
 */
public interface ReviewAssignmentSummaryProjection {
    UUID getId();

    UUID getPreviousAssignmentId();

    boolean getActive();

    String getTeamLeadId();

    Instant getAssignedAt();

    ReviewDecision getReviewDecision();

    Instant getReviewedAt();

    String getJustification();
}
