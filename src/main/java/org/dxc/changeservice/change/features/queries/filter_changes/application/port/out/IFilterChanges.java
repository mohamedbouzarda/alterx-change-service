package org.dxc.changeservice.change.features.queries.filter_changes.application.port.out;

import org.dxc.changeservice.change.features.queries.common.projections.ChangeSummaryProjection;
import org.dxc.changeservice.change.features.queries.filter_changes.application.ChangeFilter;
import org.dxc.changeservice.change.features.queries.filter_changes.application.ChangeReadScope;
import org.dxc.changeservice.seedwork.query.pagination.PageQuery;
import org.dxc.changeservice.seedwork.query.pagination.PageResult;

/**
 * Read-side port for paginated, filtered Change summaries.
 * The infrastructure layer implements this using QueryDSL.
 * This interface has zero QueryDSL imports — the application layer
 * never sees com.querydsl.* classes.
 *
 */
public interface IFilterChanges {
    PageResult<ChangeSummaryProjection> filter(
            ChangeFilter filter,
            ChangeReadScope readScope,
            PageQuery pageRequest);

    default PageResult<ChangeSummaryProjection> filter(ChangeFilter filter, PageQuery pageRequest) {
        return filter(filter, ChangeReadScope.fullAccess(), pageRequest);
    }
}
