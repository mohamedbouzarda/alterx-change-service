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
 * @param id resource identifier
 * @param key change business key
 * @param title title text
 * @param description description text
 * @param changeClientCampusId client campus identifier
 * @param status lifecycle status
 * @param probability risk probability input
 * @param impactLevel risk impact input
 * @param riskScore derived risk score
 * @param riskLevel derived risk level
 * @param changeLeadId Change Lead identifier
 * @param changeLeadFirstName Change Lead first name
 * @param changeLeadLastName Change Lead last name
 * @param createdAt creation timestamp
 * @param actions action items
 * @param attachments attachment items
 * @author SAADEN Yassin
 *
 */
public record ChangeDetailResponse(
        UUID id,
        String key,
        String title,
        String description,
        String changeClientCampusId,
        String status,
        String probability,
        String impactLevel,
        int riskScore,
        String riskLevel,
        String changeLeadId,
        String changeLeadFirstName,   // enriched via User Service — nullable
        String changeLeadLastName,    // enriched via User Service — nullable
        Instant createdAt,
        List<ActionDetailResponse> actions,
        List<AttachmentResponse> attachments
) {}
