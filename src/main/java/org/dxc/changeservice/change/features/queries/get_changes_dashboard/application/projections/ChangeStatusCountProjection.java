package org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.projections;

import org.dxc.changeservice.change.domain.enums.ChangeStatus;

/**
 * Projection for database-grouped Change counts by status.
 */
public interface ChangeStatusCountProjection {
    ChangeStatus getStatus();

    long getCount();
}
