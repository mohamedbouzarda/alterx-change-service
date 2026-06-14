package org.dxc.changeservice.change.features.queries.common.dtos;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Used only inside ChangeDetailResponse — never returned standalone.
 *
 * @author SAADEN Yassin
 */
public record ActionDetailResponse(
        UUID id,
        String title,
        String description,
        String rollbackPlan,
        String status,
        Instant createdAt,
        List<ReviewAssignmentResponse> teamLeadAssignments
) {}