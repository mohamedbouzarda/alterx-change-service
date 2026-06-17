package org.dxc.changeservice.change.features.queries.filter_changes.application;

import org.dxc.changeservice.change.features.queries.filter_changes.application.port.in.IFilterChangesHandler;
import org.dxc.changeservice.change.features.queries.filter_changes.application.port.out.IFilterChanges;
import org.dxc.changeservice.change.features.queries.common.dtos.ChangeSummaryResponse;
import org.dxc.changeservice.change.features.queries.common.mappers.ChangeProjectionToDto;
import org.dxc.changeservice.seedwork.query.dtos.PageResponse;

// No QueryDSL. No Spring. Pure application logic.
/**
 * Application handler for the filter changes use case.
 *
 * @author SAADEN Yassin
 */
public class FilterChangesHandler implements IFilterChangesHandler {

    private final IFilterChanges filterChanges;
    /**
     * Initializes FilterChangesHandler with its required collaborators.
     *
     * @param readModel read model
     */

    public FilterChangesHandler(IFilterChanges readModel) {
        this.filterChanges = readModel;
    }
    /**
     * Executes the application request.
     *
     * @param query query
     * @return handler result
     */

    @Override
    public PageResponse<ChangeSummaryResponse> handle(FilterChangesQuery query) {
        return PageResponse.from(
                filterChanges.filter(query.filter(), query.pageRequest())
                        .map(ChangeProjectionToDto::toSummaryResponse)
        );
    }
}