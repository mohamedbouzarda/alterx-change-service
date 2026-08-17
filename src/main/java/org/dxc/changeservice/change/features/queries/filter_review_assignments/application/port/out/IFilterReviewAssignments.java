package org.dxc.changeservice.change.features.queries.filter_review_assignments.application.port.out;

import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.projections.ReviewAssignmentSummaryProjection;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.ReviewAssignmentFilter;
import org.dxc.changeservice.seedwork.query.pagination.PageQuery;
import org.dxc.changeservice.seedwork.query.pagination.PageResult;

import java.util.UUID;

/**
 * Feature port for the filter review assignments use case.
 *
 */
public interface IFilterReviewAssignments {
    PageResult<ReviewAssignmentSummaryProjection> filter(
            UUID changeId,
            UUID actionId,
            ReviewAssignmentFilter filter,
            PageQuery pageRequest
    );
}
