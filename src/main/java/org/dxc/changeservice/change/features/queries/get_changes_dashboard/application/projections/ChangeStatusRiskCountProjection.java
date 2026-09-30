package org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.projections;

import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.RiskLevel;

/**
 * Projection for one cell of the database-grouped Change matrix (lifecycle status x risk level).
 *
 * <p>A single grouped read feeds the status distribution, the risk distribution and the
 * portfolio risk figures, so those figures can never disagree with each other.</p>
 */
public interface ChangeStatusRiskCountProjection {
    ChangeStatus getStatus();

    RiskLevel getRiskLevel();

    long getCount();

    /**
     * Sum of the numeric risk scores of the changes in this cell, used to derive averages.
     */
    long getRiskScoreSum();
}
