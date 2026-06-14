package org.dxc.changeservice.change.features.queries.filter_changes.application.port.in;

import org.dxc.changeservice.change.features.queries.filter_changes.application.FilterChangesQuery;
import org.dxc.changeservice.change.features.queries.common.dtos.ChangeSummaryResponse;
import org.dxc.changeservice.seedwork.application.ports.in.IQueryHandler;
import org.dxc.changeservice.seedwork.query.dtos.PageResponse;

/**
 * Application handler for the filter changes use case.
 *
 * @author SAADEN Yassin
 */
public interface IFilterChangesHandler
        extends IQueryHandler<PageResponse<ChangeSummaryResponse>, FilterChangesQuery> {
}