package org.dxc.changeservice.change.features.queries.filter_actions.application;

import org.dxc.changeservice.seedwork.query.pagination.PageQuery;

import java.util.UUID;

/**
 * Query payload for the filter actions use case.
 *
 * @param changeId parent change identifier from the resource path
 * @param filter optional criteria within the parent's action collection
 * @param pageRequest pagination and sorting request
 *
 */
public record FilterActionsQuery(
        UUID changeId,
        ActionFilter filter,
        PageQuery pageRequest
) {
}
