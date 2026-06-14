package org.dxc.changeservice.change.features.queries.get_changes_assigned_to_me.application.port.in;

import org.dxc.changeservice.change.features.queries.get_changes_assigned_to_me.application.GetChangesAssignedToMeQuery;
import org.dxc.changeservice.change.features.queries.common.dtos.ChangeSummaryResponse;
import org.dxc.changeservice.seedwork.application.ports.in.IQueryHandler;
import org.dxc.changeservice.seedwork.query.dtos.PageResponse;

/**
 * Application handler for the get changes assigned to me use case.
 *
 * @author SAADEN Yassin
 */
public interface IGetChangesAssignedToMeHandler extends IQueryHandler<PageResponse<ChangeSummaryResponse>, GetChangesAssignedToMeQuery> {
}
