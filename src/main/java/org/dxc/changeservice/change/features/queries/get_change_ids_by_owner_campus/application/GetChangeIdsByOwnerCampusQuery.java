package org.dxc.changeservice.change.features.queries.get_change_ids_by_owner_campus.application;

import org.dxc.changeservice.shared.pagination.PageQuery;

/**
 * Query payload for retrieving Change identifiers owned by a owner campus.
 *
 * @param ownerCampusId owner campus identifier
 * @param pageRequest pagination request
 */
public record GetChangeIdsByOwnerCampusQuery(
        String ownerCampusId,
        PageQuery pageRequest) {
}
