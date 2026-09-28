package org.dxc.changeservice.change.features.queries.get_changes_dashboard.application;

import java.util.Objects;

/**
 * Query for retrieving the Changes dashboard snapshot for an authenticated Change Lead.
 *
 * @param changeLeadId authenticated Change Lead identifier
 */
public record GetChangesDashboardQuery(String changeLeadId) {
    public GetChangesDashboardQuery {
        Objects.requireNonNull(changeLeadId, "changeLeadId must not be null");
    }
}
