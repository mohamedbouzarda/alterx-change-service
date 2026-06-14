package org.dxc.changeservice.change.features.queries.get_my_changes.application.port.in;

import org.dxc.changeservice.change.features.queries.get_my_changes.application.GetMyChangesQuery;
import org.dxc.changeservice.change.features.queries.common.dtos.ChangeSummaryResponse;
import org.dxc.changeservice.seedwork.application.ports.in.IQueryHandler;
import org.dxc.changeservice.seedwork.query.dtos.PageResponse;

/**
 * Application handler for the get my changes use case.
 *
 * @author SAADEN Yassin
 */
public interface IGetMyChangesHandler extends IQueryHandler<PageResponse<ChangeSummaryResponse>, GetMyChangesQuery> {
}
