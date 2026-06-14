package org.dxc.changeservice.change.features.queries.get_change_by_key.application.port.in;

import org.dxc.changeservice.change.features.queries.get_change_by_key.application.GetChangeByKeyQuery;
import org.dxc.changeservice.change.features.queries.common.dtos.ChangeDetailResponse;
import org.dxc.changeservice.seedwork.application.ports.in.IQueryHandler;

/**
 * Application handler for the get change by key use case.
 *
 * @author SAADEN Yassin
 */
public interface IGetChangeByKeyHandler extends IQueryHandler<ChangeDetailResponse, GetChangeByKeyQuery> {
}
