package org.dxc.changeservice.change.features.queries.filter_review_assignments.application.dtos;

import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO used by the review assignment summary feature.
 *
 * @param id resource identifier
 * @param teamLeadId Team Lead identifier
 * @param assignedAt assignment creation timestamp
 * @param decision recorded review decision
 * @param reviewedAt decision timestamp
 * @param justification decision justification text
 * @param isPending whether the assignment is still pending
 *
 */
public record ReviewAssignmentSummaryResponse(
        UUID    id,
        UUID    previousAssignmentId,
        boolean active,
        String  teamLeadId,
        Instant assignedAt,
        String  decision,     // null if still pending
        Instant reviewedAt,
        String  justification,
        boolean isPending
) {}
