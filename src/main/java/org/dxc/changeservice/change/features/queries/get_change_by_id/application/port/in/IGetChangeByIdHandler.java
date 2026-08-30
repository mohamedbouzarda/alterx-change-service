package org.dxc.changeservice.change.features.queries.get_change_by_id.application.port.in;

import org.dxc.changeservice.change.features.queries.get_change_by_id.application.GetChangeByIdQuery;
import org.dxc.changeservice.change.features.queries.shared.application.dtos.ChangeDetailResponse;
import org.dxc.changeservice.shared.application.ports.in.IReturnQueryHandler;

/**
 * Application handler for the get change by id use case.
 *
 */
public interface IGetChangeByIdHandler extends IReturnQueryHandler<ChangeDetailResponse, GetChangeByIdQuery> {
}
