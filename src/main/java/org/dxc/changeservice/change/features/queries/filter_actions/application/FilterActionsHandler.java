package org.dxc.changeservice.change.features.queries.filter_actions.application;

import org.dxc.changeservice.change.features.queries.filter_actions.application.port.in.IFilterActionsHandler;
import org.dxc.changeservice.change.features.queries.filter_actions.application.port.out.IFilterActions;
import org.dxc.changeservice.change.features.queries.common.dtos.ActionSummaryResponse;
import org.dxc.changeservice.change.features.queries.common.mappers.ActionProjectionToDto;
import org.dxc.changeservice.seedwork.query.dtos.PageResponse;

/**
 * Application handler for the filter actions use case.
 *
 * @author SAADEN Yassin
 */
public class FilterActionsHandler implements IFilterActionsHandler {
    private final IFilterActions filterActions;
    /**
     * Initializes FilterActionsHandler with its required collaborators.
     *
     * @param readModel read model
     */

    public FilterActionsHandler(IFilterActions readModel) {
        this.filterActions = readModel;
    }
    /**
     * Executes the application request.
     *
     * @param query query
     * @return handler result
     */

    @Override
    public PageResponse<ActionSummaryResponse> handle(FilterActionsQuery query) {
        return PageResponse.from(
                filterActions.filter(query.filter(), query.pageRequest())
                        .map(ActionProjectionToDto::toSummaryResponse)
        );
    }
}
