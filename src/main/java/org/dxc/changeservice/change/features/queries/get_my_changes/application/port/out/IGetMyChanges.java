package org.dxc.changeservice.change.features.queries.get_my_changes.application.port.out;

import org.dxc.changeservice.change.features.queries.common.projections.ChangeSummaryProjection;
import org.dxc.changeservice.seedwork.query.pagination.PageQuery;
import org.dxc.changeservice.seedwork.query.pagination.PageResult;

/**
 * Read-side port: returns paginated Change summaries for a given Change Lead.
 * Implemented by the infrastructure adapter — never touches the domain aggregate.
 *
 * @author SAADEN Yassin
 */
public interface IGetMyChanges {
    PageResult<ChangeSummaryProjection> findByChangeLeadId(String changeLeadId, PageQuery pageRequest);
}