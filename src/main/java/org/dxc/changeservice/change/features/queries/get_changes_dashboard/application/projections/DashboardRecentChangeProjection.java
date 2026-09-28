package org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.projections;

import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.RiskLevel;

import java.time.Instant;

/**
 * Flat projection for recent changes on the dashboard.
 */
public interface DashboardRecentChangeProjection {
    String getChangeKey();

    String getTitle();

    ChangeStatus getStatus();

    RiskLevel getRiskLevel();

    int getRiskScore();

    Instant getCreatedAt();

    long getActionCount();

    long getAttachmentCount();
}
