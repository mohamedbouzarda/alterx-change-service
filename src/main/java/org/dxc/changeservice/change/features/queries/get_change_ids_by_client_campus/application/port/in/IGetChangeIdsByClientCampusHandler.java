package org.dxc.changeservice.change.features.queries.get_change_ids_by_client_campus.application.port.in;

import org.dxc.changeservice.change.features.queries.get_change_ids_by_client_campus.application.GetChangeIdsByClientCampusQuery;
import org.dxc.changeservice.shared.application.ports.in.IReturnQueryHandler;
import org.dxc.changeservice.shared.pagination.dtos.PageResponse;

import java.util.UUID;

/**
 * Input port for retrieving active Change identifiers by client campus.
 */
public interface IGetChangeIdsByClientCampusHandler
        extends IReturnQueryHandler<PageResponse<UUID>, GetChangeIdsByClientCampusQuery> {
}
