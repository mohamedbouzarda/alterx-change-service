package org.dxc.changeservice.change.features.queries.filter_review_assignments.application;

import org.dxc.changeservice.change.features.queries.shared.application.ports.out.IChangeExistenceQuery;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.dtos.ReviewAssignmentSummaryResponse;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.mappers.ReviewAssignmentProjectionToDto;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.port.in.IFilterReviewAssignmentsHandler;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.port.out.IActionBelongsToChangeQuery;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.port.out.IFilterReviewAssignments;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.shared.pagination.dtos.PageResponse;

/**
 * Filters review assignments and validates explicitly addressed parent resources.
 */
public class FilterReviewAssignmentsHandler implements IFilterReviewAssignmentsHandler {

    private final IFilterReviewAssignments filterReviewAssignments;
    private final IChangeExistenceQuery changeExistenceQuery;
    private final IActionBelongsToChangeQuery actionBelongsToChangeQuery;

    public FilterReviewAssignmentsHandler(
            IFilterReviewAssignments filterReviewAssignments,
            IChangeExistenceQuery changeExistenceQuery,
            IActionBelongsToChangeQuery actionBelongsToChangeQuery
    ) {
        this.filterReviewAssignments = filterReviewAssignments;
        this.changeExistenceQuery = changeExistenceQuery;
        this.actionBelongsToChangeQuery = actionBelongsToChangeQuery;
    }

    @Override
    public PageResponse<ReviewAssignmentSummaryResponse> handle(FilterReviewAssignmentsQuery query) {
        if (!changeExistenceQuery.existsById(query.changeId())) {
            throw new ResourceNotFoundException("Change", query.changeId());
        }
        if (!actionBelongsToChangeQuery.existsByIdAndChangeId(query.actionId(), query.changeId())) {
            throw new ResourceNotFoundException("Action", query.actionId());
        }

        return PageResponse.from(
                filterReviewAssignments.filter(
                                query.changeId(), query.actionId(), query.filter(), query.pageRequest())
                        .map(ReviewAssignmentProjectionToDto::toSummaryResponse)
        );
    }
}
