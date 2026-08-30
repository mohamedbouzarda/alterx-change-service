package org.dxc.changeservice.change.features.queries.filter_actions.application;

import org.dxc.changeservice.change.features.queries.shared.application.ports.out.IChangeExistenceQuery;
import org.dxc.changeservice.change.features.queries.filter_actions.application.dtos.ActionSummaryResponse;
import org.dxc.changeservice.change.features.queries.filter_actions.application.mappers.ActionSummaryProjectionToDto;
import org.dxc.changeservice.change.features.queries.filter_actions.application.port.in.IFilterActionsHandler;
import org.dxc.changeservice.change.features.queries.filter_actions.application.port.out.IFilterActions;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.shared.pagination.dtos.PageResponse;

/**
 * Filters actions belonging to an addressed parent Change.
 */
public class FilterActionsHandler implements IFilterActionsHandler {

    private final IFilterActions filterActions;
    private final IChangeExistenceQuery changeExistenceQuery;

    public FilterActionsHandler(
            IFilterActions filterActions,
            IChangeExistenceQuery changeExistenceQuery
    ) {
        this.filterActions = filterActions;
        this.changeExistenceQuery = changeExistenceQuery;
    }

    @Override
    public PageResponse<ActionSummaryResponse> handle(FilterActionsQuery query) {
        if (!changeExistenceQuery.existsById(query.changeId())) {
            throw new ResourceNotFoundException("Change", query.changeId());
        }

        return PageResponse.from(
                filterActions.filter(query.changeId(), query.filter(), query.pageRequest())
                        .map(ActionSummaryProjectionToDto::toResponse)
        );
    }
}
