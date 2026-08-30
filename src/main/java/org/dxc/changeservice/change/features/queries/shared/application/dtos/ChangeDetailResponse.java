package org.dxc.changeservice.change.features.queries.shared.application.dtos;

import java.time.Instant;
import java.util.UUID;

/**
 * Full detail response. Returned by:
 *   GET /changes/{id}
 *   GET /changes/by-key/{key}
 *
 * @param id resource identifier
 * @param key change business key
 * @param title title text
 * @param description description text
 * @param clientCampusId client campus identifier
 * @param ownerCampusId owner campus identifier
 * @param status lifecycle status
 * @param probability risk probability input
 * @param impactLevel risk impact input
 * @param riskScore derived risk score
 * @param riskLevel derived risk level
 * @param changeLeadId Change Lead identifier
 * @param createdAt creation timestamp
 * @param actionCount number of actions belonging to the change
 * @param attachmentCount number of attachments belonging to the change
 *
 */
public record ChangeDetailResponse(
        UUID id,
        String key,
        String title,
        String description,
        String clientCampusId,
        String ownerCampusId,
        String status,
        String probability,
        String impactLevel,
        int riskScore,
        String riskLevel,
        String changeLeadId,
        Instant createdAt,
        long actionCount,
        long attachmentCount
) {}
