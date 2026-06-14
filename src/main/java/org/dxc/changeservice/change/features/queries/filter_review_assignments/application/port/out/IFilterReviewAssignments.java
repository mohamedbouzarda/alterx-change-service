package org.dxc.changeservice.change.features.queries.filter_review_assignments.application.port.out;

import org.dxc.changeservice.change.features.queries.common.projections.ReviewAssignmentSummaryProjection;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.ReviewAssignmentFilter;
import org.dxc.changeservice.seedwork.query.pagination.PageQuery;
import org.dxc.changeservice.seedwork.query.pagination.PageResult;

/**
 * Feature port for the filter review assignments use case.
 *
 * @author SAADEN Yassin
 */
public interface IFilterReviewAssignments {
    PageResult<ReviewAssignmentSummaryProjection> filter(ReviewAssignmentFilter filter,
                                                         PageQuery pageRequest);
}