package org.dxc.changeservice.change.features.queries.filter_my_assigned_actions.adapter.in.web;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * Pagination parameters for the assigned Actions endpoint.
 *
 * @param page zero-based page number
 * @param size requested page size limit
 */
public record FilterMyAssignedActionsRequest(
        @Min(value = 0, message = "Page number must be greater than or equal to 0.")
        Integer page,
        @Min(value = 1, message = "Page size must be greater than or equal to 1.")
        @Max(value = 100, message = "Page size must be less than or equal to 100.")
        Integer size
) {
    public FilterMyAssignedActionsRequest {
        page = page == null ? 0 : page;
        size = size == null ? 20 : size;
    }
}
