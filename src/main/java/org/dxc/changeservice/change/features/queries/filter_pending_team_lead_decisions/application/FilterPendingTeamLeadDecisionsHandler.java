package org.dxc.changeservice.change.features.queries.filter_pending_team_lead_decisions.application;

import org.dxc.changeservice.change.features.queries.filter_pending_team_lead_decisions.application.dtos.PendingTeamLeadDecisionResponse;
import org.dxc.changeservice.change.features.queries.filter_pending_team_lead_decisions.application.port.in.IFilterPendingTeamLeadDecisionsHandler;
import org.dxc.changeservice.change.features.queries.filter_pending_team_lead_decisions.application.port.out.IFilterPendingTeamLeadDecisions;
import org.dxc.changeservice.shared.pagination.dtos.PageResponse;

/**
 * Lists the review assignments awaiting the calling Team Lead decision.
 *
 * <p>Reuses the existing assignment model: an assignment is awaiting a decision when it has no
 * decision, has not been superseded by a replacement, and its Action is {@code IN_REVIEW} within a
 * Change in {@code TEAM_REVIEW} - the exact conditions under which {@code RecordTeamLeadDecision}
 * is accepted.</p>
 */
public class FilterPendingTeamLeadDecisionsHandler implements IFilterPendingTeamLeadDecisionsHandler {
    private final IFilterPendingTeamLeadDecisions filterPendingTeamLeadDecisions;

    public FilterPendingTeamLeadDecisionsHandler(IFilterPendingTeamLeadDecisions filterPendingTeamLeadDecisions) {
        this.filterPendingTeamLeadDecisions = filterPendingTeamLeadDecisions;
    }

    @Override
    public PageResponse<PendingTeamLeadDecisionResponse> handle(FilterPendingTeamLeadDecisionsQuery query) {
        return PageResponse.from(
                filterPendingTeamLeadDecisions.findPending(query.teamLeadId(), query.pageRequest())
                        .map(projection -> new PendingTeamLeadDecisionResponse(
                                projection.getAssignmentId(),
                                projection.getAssignedAt(),
                                projection.getChangeId(),
                                projection.getChangeKey(),
                                projection.getChangeTitle(),
                                projection.getActionId(),
                                projection.getActionKey(),
                                projection.getActionTitle())));
    }
}
