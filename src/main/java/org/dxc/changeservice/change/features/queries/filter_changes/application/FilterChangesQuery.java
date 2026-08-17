package org.dxc.changeservice.change.features.queries.filter_changes.application;

import org.dxc.changeservice.seedwork.query.pagination.PageQuery;

/**
 * Query payload for the filter changes use case.
 *
 * @param filter filter criteria
 * @param pageRequest pagination and sorting request
 *
 */
public record FilterChangesQuery(
        ChangeFilter filter,
        PageQuery pageRequest,
        ChangeReadScope readScope
) {
    public FilterChangesQuery(ChangeFilter filter, PageQuery pageRequest) {
        this(filter, pageRequest, ChangeReadScope.fullAccess());
    }
}
