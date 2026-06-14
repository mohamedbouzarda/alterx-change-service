package org.dxc.changeservice.change.features.queries.get_changes_assigned_to_me.application;

import org.dxc.changeservice.seedwork.query.pagination.PageQuery;

/**
 * Query payload for the get changes assigned to me use case.
 *
 * @param teamLeadId Team Lead identifier
 * @param pageRequest pagination and sorting request
 * @author SAADEN Yassin
 *
 */
public record GetChangesAssignedToMeQuery(String teamLeadId, PageQuery pageRequest) {}