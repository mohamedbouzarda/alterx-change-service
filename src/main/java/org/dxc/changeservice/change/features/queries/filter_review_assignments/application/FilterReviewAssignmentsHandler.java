package org.dxc.changeservice.change.features.queries.filter_review_assignments.application;

import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.port.in.IFilterReviewAssignmentsHandler;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.port.out.IFilterReviewAssignments;
import org.dxc.changeservice.change.features.queries.common.dtos.ReviewAssignmentSummaryResponse;
import org.dxc.changeservice.change.features.queries.common.mappers.ReviewAssignmentProjectionToDto;
import org.dxc.changeservice.seedwork.query.dtos.PageResponse;

/**
 * Application handler for the filter review assignments use case.
 *
 * @author SAADEN Yassin
 */
public class FilterReviewAssignmentsHandler implements IFilterReviewAssignmentsHandler {
    private final IFilterReviewAssignments filterReviewAssignments;
    /**
     * Initializes FilterReviewAssignmentsHandler with its required collaborators.
     *
     * @param readModel read model
     */

    public FilterReviewAssignmentsHandler(IFilterReviewAssignments readModel) {
        this.filterReviewAssignments = readModel;
    }
    /**
     * Executes the application request.
     *
     * @param query query
     * @return handler result
     */

    @Override
    public PageResponse<ReviewAssignmentSummaryResponse> handle(FilterReviewAssignmentsQuery query) {
        return PageResponse.from(
                filterReviewAssignments.filter(query.filter(), query.pageRequest())
                        .map(ReviewAssignmentProjectionToDto::toSummaryResponse)
        );
    }
}
