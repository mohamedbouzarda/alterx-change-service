package org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.dtos;

import java.util.List;

/**
 * Stable aggregate response for the Changes module dashboard.
 *
 * @param totalChanges total number of non-deleted changes owned by the Change Lead, in every status
 * @param activeChanges number of changes that are neither COMPLETED nor CANCELLED
 * @param atRiskActiveChanges number of active changes whose risk level is HIGH or CRITICAL
 * @param averageActiveRiskScore mean risk score of the active changes rounded to one decimal, 0 when none are active
 * @param changesByStatus distribution of changes across all ChangeStatus values, each broken down by risk level
 * @param changesByRiskLevel distribution of changes across all RiskLevel values
 * @param actionsByStatus distribution of actions across all ActionStatus values (cancelled changes excluded)
 * @param workflow aggregated review workflow readiness metrics
 * @param weeklyCreations changes created per ISO week for the last {@code 8} weeks, oldest first, zero-filled
 * @param recentChanges up to 5 changes with the most recent activity, newest first
 */
public record ChangesDashboardResponse(
        long totalChanges,
        long activeChanges,
        long atRiskActiveChanges,
        double averageActiveRiskScore,
        List<ChangeStatusCountResponse> changesByStatus,
        List<ChangeRiskLevelCountResponse> changesByRiskLevel,
        List<ActionStatusCountResponse> actionsByStatus,
        DashboardWorkflowResponse workflow,
        List<WeeklyChangeCreationResponse> weeklyCreations,
        List<RecentChangeResponse> recentChanges
) {
}
