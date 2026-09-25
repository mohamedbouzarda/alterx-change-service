package org.dxc.changeservice.change.features.queries.filter_deleted_changes.application.port.in;

import org.dxc.changeservice.change.features.queries.filter_deleted_changes.application.FilterDeletedChangesQuery;
import org.dxc.changeservice.change.features.queries.filter_deleted_changes.application.dtos.DeletedChangeSummaryResponse;
import org.dxc.changeservice.shared.application.ports.in.IReturnQueryHandler;
import org.dxc.changeservice.shared.pagination.dtos.PageResponse;

/** Application entry point for listing soft-deleted Changes. */
public interface IFilterDeletedChangesHandler extends
        IReturnQueryHandler<PageResponse<DeletedChangeSummaryResponse>, FilterDeletedChangesQuery> {
}
