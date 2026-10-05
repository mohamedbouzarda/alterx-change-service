package org.dxc.changeservice.change.features.queries.filter_pending_team_lead_decisions.application;

import org.dxc.changeservice.shared.pagination.PageQuery;

/**
 * Query payload for the pending Team Lead decisions use case.
 *
 * @param teamLeadId authenticated Team Lead, taken from the token subject and never from a request parameter
 * @param pageRequest pagination request
 */
public record FilterPendingTeamLeadDecisionsQuery(String teamLeadId, PageQuery pageRequest) {
}
