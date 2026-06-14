package org.dxc.changeservice.change.features.queries.filter_actions.application;

import org.dxc.changeservice.seedwork.query.pagination.PageQuery;

/**
 * Query payload for the filter actions use case.
 *
 * @author SAADEN Yassin
 */
public record FilterActionsQuery(
        ActionFilter filter,
        PageQuery pageRequest
) {
}
