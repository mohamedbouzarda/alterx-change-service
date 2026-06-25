package org.dxc.changeservice.change.features.queries.common.dtos;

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
 * @param status lifecycle status
 * @param riskLevel derived risk level
 * @param riskScore derived risk score
 * @param changeLeadId Change Lead identifier
 * @param createdAt creation timestamp
 * @param submittedAt outsourcing submission timestamp
 * @param actionCount number of actions
 * @param attachmentCount number of attachments
 * @author SAADEN Yassin
 *
 */
public record ChangeSummaryResponse(
        UUID id,
        String key,
        String title,
        String status,
        String riskLevel,
        int riskScore,
        String changeLeadId,    // ID only — name enrichment is not done on lists
        Instant createdAt,
        Instant submittedAt,
        long actionCount,
        long attachmentCount
) {}