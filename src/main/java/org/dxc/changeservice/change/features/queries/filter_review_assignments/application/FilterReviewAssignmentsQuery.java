package org.dxc.changeservice.change.features.queries.filter_review_assignments.application;

import org.dxc.changeservice.seedwork.query.pagination.PageQuery;

/**
 * Query payload for the filter review assignments use case.
 *
 * @param filter filter criteria
 * @param pageRequest pagination and sorting request
 * @author SAADEN Yassin
 *
 */
public record FilterReviewAssignmentsQuery(
        ReviewAssignmentFilter filter,
        PageQuery pageRequest
) {
}
