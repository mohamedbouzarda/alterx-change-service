package org.dxc.changeservice.change.features.queries.filter_deleted_changes.application;

import org.dxc.changeservice.change.features.queries.filter_deleted_changes.application.dtos.DeletedChangeSummaryResponse;
import org.dxc.changeservice.change.features.queries.filter_deleted_changes.application.port.in.IFilterDeletedChangesHandler;
import org.dxc.changeservice.change.features.queries.filter_deleted_changes.application.port.out.IFilterDeletedChanges;
import org.dxc.changeservice.shared.pagination.dtos.PageResponse;

/** Coordinates the Trash query without depending on web or persistence frameworks. */
public class FilterDeletedChangesHandler implements IFilterDeletedChangesHandler {
    private final IFilterDeletedChanges filterDeletedChanges;

    public FilterDeletedChangesHandler(IFilterDeletedChanges filterDeletedChanges) {
        this.filterDeletedChanges = filterDeletedChanges;
    }

    @Override
    public PageResponse<DeletedChangeSummaryResponse> handle(FilterDeletedChangesQuery query) {
        return PageResponse.from(filterDeletedChanges.filter(
                query.filter(), query.changeLeadId(), query.pageRequest()));
    }
}
