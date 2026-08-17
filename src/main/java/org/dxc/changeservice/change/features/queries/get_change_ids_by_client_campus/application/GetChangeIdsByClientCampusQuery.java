package org.dxc.changeservice.change.features.queries.get_change_ids_by_client_campus.application;

import org.dxc.changeservice.seedwork.query.pagination.PageQuery;

/**
 * Query payload for retrieving Change identifiers owned by a client campus.
 *
 * @param clientCampusId client campus identifier
 * @param pageRequest pagination request
 */
public record GetChangeIdsByClientCampusQuery(
        String clientCampusId,
        PageQuery pageRequest) {
}
