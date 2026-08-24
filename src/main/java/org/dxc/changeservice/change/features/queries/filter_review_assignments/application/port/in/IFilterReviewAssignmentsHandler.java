package org.dxc.changeservice.change.features.queries.filter_review_assignments.application.port.in;

import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.FilterReviewAssignmentsQuery;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.dtos.ReviewAssignmentSummaryResponse;
import org.dxc.changeservice.seedwork.application.ports.in.IReturnQueryHandler;
import org.dxc.changeservice.seedwork.pagination.dtos.PageResponse;

/**
 * Application handler for the filter review assignments use case.
 *
 */
public interface IFilterReviewAssignmentsHandler extends IReturnQueryHandler<PageResponse<ReviewAssignmentSummaryResponse>, FilterReviewAssignmentsQuery> {
}
