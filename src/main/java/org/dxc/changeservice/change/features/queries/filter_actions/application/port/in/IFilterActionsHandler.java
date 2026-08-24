package org.dxc.changeservice.change.features.queries.filter_actions.application.port.in;

import org.dxc.changeservice.change.features.queries.filter_actions.application.FilterActionsQuery;
import org.dxc.changeservice.change.features.queries.filter_actions.application.dtos.ActionSummaryResponse;
import org.dxc.changeservice.seedwork.application.ports.in.IReturnQueryHandler;
import org.dxc.changeservice.seedwork.pagination.dtos.PageResponse;

/**
 * Application handler for the filter actions use case.
 *
 */
public interface IFilterActionsHandler extends IReturnQueryHandler<PageResponse<ActionSummaryResponse>, FilterActionsQuery> {
}
