package org.dxc.changeservice.change.features.queries.filter_my_assigned_actions.application;

import org.dxc.changeservice.shared.pagination.PageQuery;

/**
 * Query payload for the my assigned Actions use case.
 *
 * @param teamLeadId authenticated Team Lead, taken from the token subject and never from a request parameter
 * @param pageRequest pagination request
 */
public record FilterMyAssignedActionsQuery(String teamLeadId, PageQuery pageRequest) {
}
