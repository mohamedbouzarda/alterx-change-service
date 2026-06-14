package org.dxc.changeservice.change.features.queries.filter_actions.application.port.in;

import org.dxc.changeservice.change.features.queries.filter_actions.application.FilterActionsQuery;
import org.dxc.changeservice.change.features.queries.common.dtos.ActionSummaryResponse;
import org.dxc.changeservice.seedwork.application.ports.in.IQueryHandler;
import org.dxc.changeservice.seedwork.query.dtos.PageResponse;

/**
 * Application handler for the filter actions use case.
 *
 * @author SAADEN Yassin
 */
public interface IFilterActionsHandler extends IQueryHandler<PageResponse<ActionSummaryResponse>, FilterActionsQuery> {
}
