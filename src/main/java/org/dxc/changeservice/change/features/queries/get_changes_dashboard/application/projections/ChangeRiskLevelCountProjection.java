package org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.projections;

import org.dxc.changeservice.change.domain.enums.RiskLevel;

/**
 * Projection for database-grouped Change counts by risk level.
 */
public interface ChangeRiskLevelCountProjection {
    RiskLevel getRiskLevel();

    long getCount();
}
