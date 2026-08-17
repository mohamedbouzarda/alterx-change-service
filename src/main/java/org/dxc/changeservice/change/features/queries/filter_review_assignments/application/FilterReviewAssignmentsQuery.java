package org.dxc.changeservice.change.features.queries.filter_review_assignments.application;

import org.dxc.changeservice.seedwork.query.pagination.PageQuery;

import java.util.UUID;

/**
 * Query payload for the filter review assignments use case.
 *
 * @param changeId parent change identifier from the resource path
 * @param actionId parent action identifier from the resource path
 * @param filter optional criteria within the action's review-assignment collection
 * @param pageRequest pagination and sorting request
 *
 */
public record FilterReviewAssignmentsQuery(
        UUID changeId,
        UUID actionId,
        ReviewAssignmentFilter filter,
        PageQuery pageRequest
) {
}
