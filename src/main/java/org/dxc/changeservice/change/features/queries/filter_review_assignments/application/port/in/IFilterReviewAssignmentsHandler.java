package org.dxc.changeservice.change.features.queries.filter_review_assignments.application.port.in;

import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.FilterReviewAssignmentsQuery;
import org.dxc.changeservice.change.features.queries.common.dtos.ReviewAssignmentSummaryResponse;
import org.dxc.changeservice.seedwork.application.ports.in.IQueryHandler;
import org.dxc.changeservice.seedwork.query.dtos.PageResponse;

/**
 * Application handler for the filter review assignments use case.
 *
 * @author SAADEN Yassin
 */
public interface IFilterReviewAssignmentsHandler extends IQueryHandler<PageResponse<ReviewAssignmentSummaryResponse>, FilterReviewAssignmentsQuery> {
}
