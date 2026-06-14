// features/queries/shared/dto/ReviewAssignmentSummaryResponse.java
package org.dxc.changeservice.change.features.queries.common.dtos;

import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO used by the review assignment summary feature.
 *
 * @author SAADEN Yassin
 */
public record ReviewAssignmentSummaryResponse(
        UUID    id,
        UUID    actionId,
        String  actionTitle,
        UUID    changeId,
        String  changeKey,
        String  teamLeadId,
        Instant assignedAt,
        String  decision,     // null if still pending
        Instant reviewedAt,
        String  justification,
        boolean isPending
) {}