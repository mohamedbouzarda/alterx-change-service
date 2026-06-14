package org.dxc.changeservice.change.features.queries.filter_actions.application.port.out;

import org.dxc.changeservice.change.features.queries.common.projections.ActionSummaryProjection;
import org.dxc.changeservice.change.features.queries.filter_actions.application.ActionFilter;
import org.dxc.changeservice.seedwork.query.pagination.PageQuery;
import org.dxc.changeservice.seedwork.query.pagination.PageResult;

/**
 * Feature port for the filter actions use case.
 *
 * @author SAADEN Yassin
 */
public interface IFilterActions {
    PageResult<ActionSummaryProjection> filter(ActionFilter filter, PageQuery pageRequest);
}
