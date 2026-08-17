package org.dxc.changeservice.change.features.queries.filter_actions.application.port.out;

import org.dxc.changeservice.change.features.queries.filter_actions.application.projections.ActionSummaryProjection;
import org.dxc.changeservice.change.features.queries.filter_actions.application.ActionFilter;
import org.dxc.changeservice.seedwork.query.pagination.PageQuery;
import org.dxc.changeservice.seedwork.query.pagination.PageResult;

import java.util.UUID;

/**
 * Feature port for the filter actions use case.
 *
 */
public interface IFilterActions {
    PageResult<ActionSummaryProjection> filter(
            UUID changeId,
            ActionFilter filter,
            PageQuery pageRequest
    );
}
