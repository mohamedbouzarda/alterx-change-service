package org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.dtos;

/**
 * Distribution entry for Action status.
 *
 * @param status action status enum name
 * @param count total count of actions in this status
 */
public record ActionStatusCountResponse(
        String status,
        long count
) {
}
