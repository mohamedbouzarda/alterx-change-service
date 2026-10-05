package org.dxc.changeservice.change.features.queries.filter_pending_team_lead_decisions.application.port.in;

import org.dxc.changeservice.change.features.queries.filter_pending_team_lead_decisions.application.FilterPendingTeamLeadDecisionsQuery;
import org.dxc.changeservice.change.features.queries.filter_pending_team_lead_decisions.application.dtos.PendingTeamLeadDecisionResponse;
import org.dxc.changeservice.shared.application.ports.in.IReturnQueryHandler;
import org.dxc.changeservice.shared.pagination.dtos.PageResponse;

/**
 * Application handler for the pending Team Lead decisions use case.
 */
public interface IFilterPendingTeamLeadDecisionsHandler
        extends IReturnQueryHandler<PageResponse<PendingTeamLeadDecisionResponse>, FilterPendingTeamLeadDecisionsQuery> {
}
