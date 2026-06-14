package org.dxc.changeservice.change.features.queries.get_my_changes.application;

import org.dxc.changeservice.seedwork.query.pagination.PageQuery;

/**
 * Query payload for the get my changes use case.
 *
 * @author SAADEN Yassin
 */
public record GetMyChangesQuery(String changeLeadId, PageQuery pageRequest) {}