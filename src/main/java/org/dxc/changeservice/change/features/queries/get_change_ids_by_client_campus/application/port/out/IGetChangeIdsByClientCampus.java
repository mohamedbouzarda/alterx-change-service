package org.dxc.changeservice.change.features.queries.get_change_ids_by_client_campus.application.port.out;

import org.dxc.changeservice.change.domain.valueobjects.CampusId;
import org.dxc.changeservice.seedwork.query.pagination.PageQuery;
import org.dxc.changeservice.seedwork.query.pagination.PageResult;

import java.util.UUID;

/**
 * Read-side port for active Change identifiers associated with a client campus.
 */
public interface IGetChangeIdsByClientCampus {

    PageResult<UUID> findActiveIdsByClientCampusId(
            CampusId campusId,
            PageQuery pageRequest);
}
