package org.dxc.changeservice.change.features.queries.get_action_by_id.application.dtos;

import java.time.Instant;
import java.util.UUID;

/**
 * Detail response for one Action. Review assignments are loaded separately.
 */
public record ActionDetailResponse(
        UUID id,
        String key,
        String title,
        String description,
        String rollbackPlan,
        String status,
        Instant createdAt,
        long assignmentCount,
        long pendingAssignmentCount,
        long approvedCount,
        long reworkRequestedCount,
        long replacementRequiredCount
) {
    public ActionDetailResponse(
            UUID id,
            String title,
            String description,
            String rollbackPlan,
            String status,
            Instant createdAt,
            long assignmentCount,
            long pendingAssignmentCount,
            long approvedCount,
            long reworkRequestedCount,
            long replacementRequiredCount
    ) {
        this(id, null, title, description, rollbackPlan, status, createdAt,
                assignmentCount, pendingAssignmentCount, approvedCount,
                reworkRequestedCount, replacementRequiredCount);
    }
}
