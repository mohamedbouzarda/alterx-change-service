package org.dxc.changeservice.change.features.queries.get_change_ids_by_owner_campus.application;

import org.dxc.changeservice.change.domain.valueobjects.CampusId;
import org.dxc.changeservice.change.features.queries.get_change_ids_by_owner_campus.application.port.in.IGetChangeIdsByOwnerCampusHandler;
import org.dxc.changeservice.change.features.queries.get_change_ids_by_owner_campus.application.port.out.IGetChangeIdsByOwnerCampus;
import org.dxc.changeservice.shared.pagination.dtos.PageResponse;

import java.util.UUID;

/**
 * Application handler for retrieving active Change identifiers by owner campus.
 */
public class GetChangeIdsByOwnerCampusHandler implements IGetChangeIdsByOwnerCampusHandler {

    private final IGetChangeIdsByOwnerCampus getChangeIdsByOwnerCampus;

    public GetChangeIdsByOwnerCampusHandler(IGetChangeIdsByOwnerCampus getChangeIdsByOwnerCampus) {
        this.getChangeIdsByOwnerCampus = getChangeIdsByOwnerCampus;
    }

    @Override
    public PageResponse<UUID> handle(GetChangeIdsByOwnerCampusQuery query) {
        CampusId campusId = CampusId.of(query.ownerCampusId());
        return PageResponse.from(getChangeIdsByOwnerCampus.findActiveIdsByOwnerCampusId(campusId, query.pageRequest()));
    }
}
