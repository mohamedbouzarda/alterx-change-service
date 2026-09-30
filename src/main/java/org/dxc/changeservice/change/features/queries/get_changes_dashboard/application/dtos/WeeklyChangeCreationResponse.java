package org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.dtos;

/**
 * Number of changes created during one ISO week (Monday to Sunday, UTC).
 *
 * @param weekStart ISO-8601 date (yyyy-MM-dd) of the Monday that starts the week
 * @param count changes created in that week, including ones later cancelled
 */
public record WeeklyChangeCreationResponse(
        String weekStart,
        long count
) {
}
