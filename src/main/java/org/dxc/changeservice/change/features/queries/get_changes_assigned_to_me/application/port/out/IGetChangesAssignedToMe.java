package org.dxc.changeservice.change.features.queries.get_changes_assigned_to_me.application.port.out;

import org.dxc.changeservice.change.features.queries.common.projections.ChangeSummaryProjection;
import org.dxc.changeservice.seedwork.query.pagination.PageQuery;
import org.dxc.changeservice.seedwork.query.pagination.PageResult;

/**
 * Read-side port: returns paginated Change summaries where the team lead
 * has a pending review assignment.
 *
 * @author SAADEN Yassin
 */
public interface IGetChangesAssignedToMe {
    PageResult<ChangeSummaryProjection> findByAssignedTeamLeadId(String teamLeadId, PageQuery pageRequest);
}