package org.dxc.changeservice.change.features.queries.filter_actions.application.dtos;

import java.time.Instant;
import java.util.UUID;

/**
 * Flat response for paginated Action lists scoped to one Change.
 *
 * @param id resource identifier
 * @param title title text
 * @param status lifecycle status
 * @param createdAt creation timestamp
 * @param assignmentCount number of assignments
 * @param pendingAssignmentCount number of pending assignments
 */
public record ActionSummaryResponse(
        UUID id,
        String key,
        String title,
        String status,
        Instant createdAt,
        long assignmentCount,        // total assignments (all history)
        long pendingAssignmentCount, // currently pending (awaiting decision)
        long approvedCount,
        long reworkRequestedCount,
        long replacementRequiredCount
) {
    public ActionSummaryResponse(
            UUID id,
            String title,
            String status,
            Instant createdAt,
            long assignmentCount,
            long pendingAssignmentCount,
            long approvedCount,
            long reworkRequestedCount,
            long replacementRequiredCount
    ) {
        this(id, null, title, status, createdAt, assignmentCount, pendingAssignmentCount,
                approvedCount, reworkRequestedCount, replacementRequiredCount);
    }
}
