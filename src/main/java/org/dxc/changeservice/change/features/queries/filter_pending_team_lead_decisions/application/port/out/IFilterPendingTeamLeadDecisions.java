package org.dxc.changeservice.change.features.queries.filter_pending_team_lead_decisions.application.port.out;

import org.dxc.changeservice.change.features.queries.filter_pending_team_lead_decisions.application.projections.PendingTeamLeadDecisionProjection;
import org.dxc.changeservice.shared.pagination.PageQuery;
import org.dxc.changeservice.shared.pagination.PageResult;

/**
 * Feature port for reading the review assignments awaiting a Team Lead decision.
 */
public interface IFilterPendingTeamLeadDecisions {

    /**
     * Returns the Team Lead current, undecided assignments on Actions under review,
     * oldest assignment first.
     *
     * @param teamLeadId Team Lead identifier
     * @param pageRequest pagination request
     * @return one page of pending assignments
     */
    PageResult<PendingTeamLeadDecisionProjection> findPending(String teamLeadId, PageQuery pageRequest);
}
