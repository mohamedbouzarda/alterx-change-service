package org.dxc.changeservice.change.features.queries.get_change_by_key.application.port.in;

import org.dxc.changeservice.change.features.queries.get_change_by_key.application.GetChangeByKeyQuery;
import org.dxc.changeservice.change.features.queries.shared.application.dtos.ChangeDetailResponse;
import org.dxc.changeservice.shared.application.ports.in.IReturnQueryHandler;

/**
 * Application handler for the get change by key use case.
 *
 */
public interface IGetChangeByKeyHandler extends IReturnQueryHandler<ChangeDetailResponse, GetChangeByKeyQuery> {
}
