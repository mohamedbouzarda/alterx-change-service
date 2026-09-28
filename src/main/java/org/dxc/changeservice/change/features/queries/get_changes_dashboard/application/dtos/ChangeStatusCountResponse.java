package org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.dtos;

/**
 * Distribution entry for Change status.
 *
 * @param status change status enum name
 * @param count total count of changes in this status
 */
public record ChangeStatusCountResponse(
        String status,
        long count
) {
}
