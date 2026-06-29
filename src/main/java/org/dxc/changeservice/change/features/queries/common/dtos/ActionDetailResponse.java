package org.dxc.changeservice.change.features.queries.common.dtos;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 *  Used only inside ChangeDetailResponse — never returned standalone.
 *
 * @param id resource identifier
 * @param title title text
 * @param description description text
 * @param rollbackPlan rollback plan text
 * @param status lifecycle status
 * @param createdAt creation timestamp
 * @param teamLeadAssignments Team Lead assignment history
 * @author SAADEN Yassin
 *
 */
public record ActionDetailResponse(
        UUID id,
        String title,
        String description,
        String rollbackPlan,
        String status,
        boolean unsubmittedChanges,
        Instant createdAt,
        List<ReviewAssignmentResponse> teamLeadAssignments
) {}
