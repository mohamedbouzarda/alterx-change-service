package org.dxc.changeservice.change.features.queries.get_change_ids_by_owner_campus.application.port.out;

import org.dxc.changeservice.change.domain.valueobjects.CampusId;
import org.dxc.changeservice.shared.pagination.PageQuery;
import org.dxc.changeservice.shared.pagination.PageResult;

import java.util.UUID;

/**
 * Read-side port for active Change identifiers associated with a owner campus.
 */
public interface IGetChangeIdsByOwnerCampus {

    PageResult<UUID> findActiveIdsByOwnerCampusId(
            CampusId campusId,
            PageQuery pageRequest);
}
