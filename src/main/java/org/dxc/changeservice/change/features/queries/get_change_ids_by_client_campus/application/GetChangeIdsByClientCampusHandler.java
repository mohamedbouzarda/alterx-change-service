package org.dxc.changeservice.change.features.queries.get_change_ids_by_client_campus.application;

import org.dxc.changeservice.change.domain.valueobjects.CampusId;
import org.dxc.changeservice.change.features.queries.get_change_ids_by_client_campus.application.port.in.IGetChangeIdsByClientCampusHandler;
import org.dxc.changeservice.change.features.queries.get_change_ids_by_client_campus.application.port.out.IGetChangeIdsByClientCampus;
import org.dxc.changeservice.seedwork.pagination.dtos.PageResponse;

import java.util.UUID;

/**
 * Application handler for retrieving active Change identifiers by client campus.
 */
public class GetChangeIdsByClientCampusHandler implements IGetChangeIdsByClientCampusHandler {

    private final IGetChangeIdsByClientCampus readModel;

    public GetChangeIdsByClientCampusHandler(IGetChangeIdsByClientCampus readModel) {
        this.readModel = readModel;
    }

    @Override
    public PageResponse<UUID> handle(GetChangeIdsByClientCampusQuery query) {
        CampusId campusId = CampusId.of(query.clientCampusId());
        return PageResponse.from(readModel.findActiveIdsByClientCampusId(campusId, query.pageRequest()));
    }
}
