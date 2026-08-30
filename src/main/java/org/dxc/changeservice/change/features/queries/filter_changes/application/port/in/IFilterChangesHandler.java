package org.dxc.changeservice.change.features.queries.filter_changes.application.port.in;

import org.dxc.changeservice.change.features.queries.filter_changes.application.FilterChangesQuery;
import org.dxc.changeservice.change.features.queries.shared.application.dtos.ChangeSummaryResponse;
import org.dxc.changeservice.shared.application.ports.in.IReturnQueryHandler;
import org.dxc.changeservice.shared.pagination.dtos.PageResponse;

/**
 * Application handler for the filter changes use case.
 *
 */
public interface IFilterChangesHandler
        extends IReturnQueryHandler<PageResponse<ChangeSummaryResponse>, FilterChangesQuery> {
}