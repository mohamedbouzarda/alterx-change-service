package org.dxc.changeservice.change.features.queries.common.dtos;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Full detail response. Returned by:
 *   GET /changes/{id}
 *   GET /changes/by-key/{key}
 *
 * changeLeadFirstName / changeLeadLastName come from the User Service via Feign.
 * They are null when the User Service circuit is open — callers must handle null gracefully.
 *
 * @author SAADEN Yassin
 */
public record ChangeDetailResponse(
        UUID id,
        String key,
        String title,
        String description,
        String status,
        String probability,
        String impactLevel,
        int riskScore,
        String riskLevel,
        String changeLeadId,
        String changeLeadFirstName,   // enriched via User Service — nullable
        String changeLeadLastName,    // enriched via User Service — nullable
        Instant createdAt,
        Instant submittedAt,
        List<ActionDetailResponse> actions,
        List<AttachmentResponse> attachments
) {}