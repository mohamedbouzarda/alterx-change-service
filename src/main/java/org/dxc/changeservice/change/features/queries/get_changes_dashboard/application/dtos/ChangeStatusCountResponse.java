package org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.dtos;

import java.util.List;

/**
 * Distribution entry for Change status, broken down by risk level.
 *
 * @param status change status enum name
 * @param count total count of changes in this status
 * @param byRisk count of these changes for every risk level, in declaration order (zero-filled)
 */
public record ChangeStatusCountResponse(
        String status,
        long count,
        List<ChangeRiskLevelCountResponse> byRisk
) {
}
