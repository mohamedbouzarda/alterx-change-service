// features/queries/filter_changes/application/FilterChangesQuery.java
package org.dxc.changeservice.change.features.queries.filter_changes.application;

import org.dxc.changeservice.seedwork.query.pagination.PageQuery;

/**
 * Query payload for the filter changes use case.
 *
 * @author SAADEN Yassin
 */
public record FilterChangesQuery(
        ChangeFilter filter,
        PageQuery pageRequest
) {
}