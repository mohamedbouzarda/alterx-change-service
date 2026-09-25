package org.dxc.changeservice.change.features.queries.filter_deleted_changes.application;

import org.dxc.changeservice.shared.pagination.PageQuery;

/**
 * Query for the authenticated Change Lead's paginated Trash view.
 *
 * @param filter requested filtering criteria
 * @param pageRequest pagination and ordering request
 * @param changeLeadId trusted authenticated Change Lead identifier
 */
public record FilterDeletedChangesQuery(
        DeletedChangeFilter filter,
        PageQuery pageRequest,
        String changeLeadId
) {
}
