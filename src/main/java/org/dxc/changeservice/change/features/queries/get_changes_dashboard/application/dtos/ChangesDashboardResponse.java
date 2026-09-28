package org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.dtos;

import java.util.List;

/**
 * Stable aggregate response for the Changes module dashboard.
 *
 * @param totalChanges total number of active changes owned by the Change Lead
 * @param activeChanges number of changes that are neither COMPLETED nor CANCELLED
 * @param changesByStatus distribution of changes across all ChangeStatus values
 * @param changesByRiskLevel distribution of changes across all RiskLevel values
 * @param actionsByStatus distribution of actions across all ActionStatus values
 * @param workflow aggregated workflow readiness and execution progress metrics
 * @param recentChanges up to 5 newest changes sorted by createdAt descending
 */
public record ChangesDashboardResponse(
        long totalChanges,
        long activeChanges,
        List<ChangeStatusCountResponse> changesByStatus,
        List<ChangeRiskLevelCountResponse> changesByRiskLevel,
        List<ActionStatusCountResponse> actionsByStatus,
        DashboardWorkflowResponse workflow,
        List<RecentChangeResponse> recentChanges
) {
}
