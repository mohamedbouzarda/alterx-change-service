package org.dxc.changeservice.change.features.queries.common.dtos;

import java.time.Instant;

/**
 * Response DTO used by the review assignment feature.
 *
 * @author SAADEN Yassin
 */
public record ReviewAssignmentResponse(
        String teamLeadId,
        Instant assignedAt,
        String decision,        // null if still pending
        Instant reviewedAt,     // null if still pending
        String justification,   // null if still pending
        boolean isPending
) {
}