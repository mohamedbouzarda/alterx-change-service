package org.dxc.changeservice.change.features.queries.common.dtos;

import java.time.Instant;
import java.util.UUID;

/**
 * Lean list item. Returned by paginated list endpoints.
 * No nested collections — actionCount and attachmentCount are computed
 * via JOIN COUNT queries to avoid loading full object graphs.
 *
 * @author SAADEN Yassin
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