// features/queries/shared/dto/ReviewAssignmentSummaryResponse.java
package org.dxc.changeservice.change.features.queries.common.dtos;

import java.time.Instant;
import java.util.UUID;

/**
 * Response DTO used by the review assignment summary feature.
 *
 * @param id resource identifier
 * @param actionId action identifier
 * @param actionTitle action title
 * @param changeId change aggregate identifier
 * @param changeKey change business key
 * @param teamLeadId Team Lead identifier
 * @param assignedAt assignment creation timestamp
 * @param decision recorded review decision
 * @param reviewedAt decision timestamp
 * @param justification decision justification text
 * @param isPending whether the assignment is still pending
 * @author SAADEN Yassin
 *
 */
public record ReviewAssignmentSummaryResponse(
        UUID    id,
        UUID    previousAssignmentId,
        boolean active,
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
