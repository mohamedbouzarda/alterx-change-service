package org.dxc.changeservice.change.features.queries.filter_actions.application;

import org.dxc.changeservice.seedwork.query.pagination.PageQuery;

/**
 * Query payload for the filter actions use case.
 *
 * @param filter filter criteria
 * @param pageRequest pagination and sorting request
 * @author SAADEN Yassin
 *
 */
public record FilterActionsQuery(
        ActionFilter filter,
        PageQuery pageRequest
) {
}
