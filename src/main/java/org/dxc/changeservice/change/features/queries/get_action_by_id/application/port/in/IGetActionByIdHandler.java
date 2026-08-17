package org.dxc.changeservice.change.features.queries.get_action_by_id.application.port.in;

import org.dxc.changeservice.change.features.queries.get_action_by_id.application.dtos.ActionDetailResponse;
import org.dxc.changeservice.change.features.queries.get_action_by_id.application.GetActionByIdQuery;
import org.dxc.changeservice.seedwork.application.ports.in.IReturnQueryHandler;

/**
 * Application boundary for retrieving one Action.
 */
public interface IGetActionByIdHandler extends IReturnQueryHandler<ActionDetailResponse, GetActionByIdQuery> {
}
