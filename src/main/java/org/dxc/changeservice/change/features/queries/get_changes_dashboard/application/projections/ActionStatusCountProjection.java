package org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.projections;

import org.dxc.changeservice.change.domain.enums.ActionStatus;

/**
 * Projection for database-grouped Action counts by status.
 */
public interface ActionStatusCountProjection {
    ActionStatus getStatus();

    long getCount();
}
