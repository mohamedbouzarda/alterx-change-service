package org.dxc.changeservice.change.features.queries.filter_deleted_changes.application.dtos;

import java.time.Instant;
import java.util.UUID;

/**
 * Compact Trash item containing the resource identifier required by Restore.
 *
 * @param id Change aggregate identifier
 * @param key immutable business key
 * @param title Change title
 * @param clientCampusId client campus identifier
 * @param ownerCampusId owner campus snapshot
 * @param status lifecycle status at deletion
 * @param riskLevel derived risk level
 * @param riskScore derived risk score
 * @param createdAt creation timestamp
 * @param deletedAt soft-deletion timestamp
 * @param actionCount non-deleted action count
 * @param attachmentCount non-deleted attachment count
 */
public record DeletedChangeSummaryResponse(
        UUID id,
        String key,
        String title,
        String clientCampusId,
        String ownerCampusId,
        String status,
        String riskLevel,
        int riskScore,
        Instant createdAt,
        Instant deletedAt,
        long actionCount,
        long attachmentCount
) {
}
