package org.dxc.changeservice.change.features.queries.common.dtos;

import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO used by the review assignment feature.
 *
 * @param teamLeadId Team Lead identifier
 * @param assignedAt assignment creation timestamp
 * @param decision recorded review decision
 * @param reviewedAt decision timestamp
 * @param justification decision justification text
 * @param isPending whether the assignment is still pending
 * @author SAADEN Yassin
 *
 */
public record ReviewAssignmentResponse(
        UUID id,
        UUID previousAssignmentId,
        String teamLeadId,
        Instant assignedAt,
        String decision,        // null if still pending
        Instant reviewedAt,     // null if still pending
        String justification,   // null if still pending
        boolean isPending,
        boolean isActive
) {
}
