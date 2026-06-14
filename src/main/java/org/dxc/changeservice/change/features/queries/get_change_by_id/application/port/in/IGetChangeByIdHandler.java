package org.dxc.changeservice.change.features.queries.get_change_by_id.application.port.in;

import org.dxc.changeservice.change.features.queries.get_change_by_id.application.GetChangeByIdQuery;
import org.dxc.changeservice.change.features.queries.common.dtos.ChangeDetailResponse;
import org.dxc.changeservice.seedwork.application.ports.in.IQueryHandler;

/**
 * Application handler for the get change by id use case.
 *
 * @author SAADEN Yassin
 */
public interface IGetChangeByIdHandler extends IQueryHandler<ChangeDetailResponse, GetChangeByIdQuery> {
}
