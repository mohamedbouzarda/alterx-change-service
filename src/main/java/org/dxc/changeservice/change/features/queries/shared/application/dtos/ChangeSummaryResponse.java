package org.dxc.changeservice.change.features.queries.shared.application.dtos;

import java.time.Instant;
import java.util.UUID;

/**
 * Lean list item. Returned by paginated list endpoints.
 * No nested collections — actionCount and attachmentCount are computed
 * via JOIN COUNT queries to avoid loading full object graphs.
 *
 * @param id resource identifier
 * @param key change business key
 * @param title title text
 * @param clientCampusId client campus identifier
 * @param ownerCampusId owner campus identifier
 * @param status lifecycle status
 * @param riskLevel derived risk level
 * @param riskScore derived risk score
 * @param changeLeadId Change Lead identifier
 * @param createdAt creation timestamp
 * @param actionCount number of actions
 * @param attachmentCount number of attachments
 *
 */
public record ChangeSummaryResponse(
        UUID id,
        String key,
        String title,
        String clientCampusId,
        String ownerCampusId,
        String status,
        String riskLevel,
        int riskScore,
        String changeLeadId,    // ID only — name enrichment is not done on lists
        Instant createdAt,
        long actionCount,
        long attachmentCount
) {}
