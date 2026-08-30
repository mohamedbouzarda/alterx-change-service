package org.dxc.changeservice.change.features.queries.get_change_ids_by_owner_campus.application.port.in;

import org.dxc.changeservice.change.features.queries.get_change_ids_by_owner_campus.application.GetChangeIdsByOwnerCampusQuery;
import org.dxc.changeservice.shared.application.ports.in.IReturnQueryHandler;
import org.dxc.changeservice.shared.pagination.dtos.PageResponse;

import java.util.UUID;

/**
 * Input port for retrieving active Change identifiers by client campus.
 */
public interface IGetChangeIdsByOwnerCampusHandler
        extends IReturnQueryHandler<PageResponse<UUID>, GetChangeIdsByOwnerCampusQuery> {
}
