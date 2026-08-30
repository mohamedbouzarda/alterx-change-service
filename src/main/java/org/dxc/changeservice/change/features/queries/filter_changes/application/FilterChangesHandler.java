package org.dxc.changeservice.change.features.queries.filter_changes.application;

import org.dxc.changeservice.change.features.queries.shared.application.mappers.ChangeProjectionToDto;
import org.dxc.changeservice.change.features.queries.shared.application.dtos.ChangeSummaryResponse;
import org.dxc.changeservice.change.features.queries.filter_changes.application.port.in.IFilterChangesHandler;
import org.dxc.changeservice.change.features.queries.filter_changes.application.port.out.IFilterChanges;
import org.dxc.changeservice.shared.pagination.dtos.PageResponse;

/**
 * Applies the requested filter and read scope to the Change read model.
 */
public class FilterChangesHandler implements IFilterChangesHandler {

    private final IFilterChanges filterChanges;

    public FilterChangesHandler(IFilterChanges filterChanges) {
        this.filterChanges = filterChanges;
    }

    @Override
    public PageResponse<ChangeSummaryResponse> handle(FilterChangesQuery query) {
        return PageResponse.from(
                filterChanges.filter(query.filter(), query.readScope(), query.pageRequest())
                        .map(ChangeProjectionToDto::toSummaryResponse)
        );
    }
}
