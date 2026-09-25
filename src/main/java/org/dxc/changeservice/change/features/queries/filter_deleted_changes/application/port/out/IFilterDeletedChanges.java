package org.dxc.changeservice.change.features.queries.filter_deleted_changes.application.port.out;

import org.dxc.changeservice.change.features.queries.filter_deleted_changes.application.DeletedChangeFilter;
import org.dxc.changeservice.change.features.queries.filter_deleted_changes.application.dtos.DeletedChangeSummaryResponse;
import org.dxc.changeservice.shared.pagination.PageQuery;
import org.dxc.changeservice.shared.pagination.PageResult;

/** Read-side port for the authenticated Change Lead's Trash view. */
public interface IFilterDeletedChanges {
    PageResult<DeletedChangeSummaryResponse> filter(
            DeletedChangeFilter filter,
            String changeLeadId,
            PageQuery pageRequest
    );
}
