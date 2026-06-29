package org.dxc.changeservice.change.features.queries.common.projections;

import org.dxc.changeservice.change.domain.enums.ReviewDecision;

import java.time.Instant;
import java.util.UUID;

/**
 * Flat projection for paginated ReviewAssignment queries.
 * Includes parent Action and Change context so the frontend
 * can show full context without a second request.
 *
 * @author SAADEN Yassin
 */
public interface ReviewAssignmentSummaryProjection {
    UUID getId();

    UUID getPreviousAssignmentId();

    boolean getActive();

    UUID getActionId();

    String getActionTitle();

    UUID getChangeId();

    String getChangeKey();

    String getTeamLeadId();

    Instant getAssignedAt();

    ReviewDecision getReviewDecision();

    Instant getReviewedAt();

    String getJustification();
}
