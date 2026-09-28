package org.dxc.changeservice.change.features.queries.get_changes_dashboard.application;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.dtos.*;
import org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.port.in.IGetChangesDashboardHandler;
import org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.port.out.IChangesDashboardQuery;
import org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.projections.*;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Application query handler computing the Changes dashboard snapshot for an authenticated Change Lead.
 */
public class GetChangesDashboardHandler implements IGetChangesDashboardHandler {

    private static final int RECENT_CHANGES_LIMIT = 5;

    private final IChangesDashboardQuery dashboardQuery;

    public GetChangesDashboardHandler(IChangesDashboardQuery dashboardQuery) {
        this.dashboardQuery = dashboardQuery;
    }

    @Override
    public ChangesDashboardResponse handle(GetChangesDashboardQuery query) {
        String changeLeadId = query.changeLeadId();

        // 1. Changes by Status
        List<ChangeStatusCountProjection> statusProjections = dashboardQuery.countChangesByStatus(changeLeadId);
        Map<ChangeStatus, Long> statusCounts = new EnumMap<>(ChangeStatus.class);
        if (statusProjections != null) {
            for (ChangeStatusCountProjection p : statusProjections) {
                if (p.getStatus() != null) {
                    statusCounts.put(p.getStatus(), p.getCount());
                }
            }
        }

        List<ChangeStatusCountResponse> changesByStatus = new ArrayList<>(ChangeStatus.values().length);
        long totalChanges = 0;
        long activeChanges = 0;
        for (ChangeStatus status : ChangeStatus.values()) {
            long count = statusCounts.getOrDefault(status, 0L);
            changesByStatus.add(new ChangeStatusCountResponse(status.name(), count));
            totalChanges += count;
            if (status != ChangeStatus.COMPLETED && status != ChangeStatus.CANCELLED) {
                activeChanges += count;
            }
        }

        // 2. Changes by Risk Level
        List<ChangeRiskLevelCountProjection> riskProjections = dashboardQuery.countChangesByRiskLevel(changeLeadId);
        Map<RiskLevel, Long> riskCounts = new EnumMap<>(RiskLevel.class);
        if (riskProjections != null) {
            for (ChangeRiskLevelCountProjection p : riskProjections) {
                if (p.getRiskLevel() != null) {
                    riskCounts.put(p.getRiskLevel(), p.getCount());
                }
            }
        }

        List<ChangeRiskLevelCountResponse> changesByRiskLevel = new ArrayList<>(RiskLevel.values().length);
        for (RiskLevel riskLevel : RiskLevel.values()) {
            long count = riskCounts.getOrDefault(riskLevel, 0L);
            changesByRiskLevel.add(new ChangeRiskLevelCountResponse(riskLevel.name(), count));
        }

        // 3. Actions by Status
        List<ActionStatusCountProjection> actionProjections = dashboardQuery.countActionsByStatus(changeLeadId);
        Map<ActionStatus, Long> actionCounts = new EnumMap<>(ActionStatus.class);
        if (actionProjections != null) {
            for (ActionStatusCountProjection p : actionProjections) {
                if (p.getStatus() != null) {
                    actionCounts.put(p.getStatus(), p.getCount());
                }
            }
        }

        List<ActionStatusCountResponse> actionsByStatus = new ArrayList<>(ActionStatus.values().length);
        for (ActionStatus actionStatus : ActionStatus.values()) {
            long count = actionCounts.getOrDefault(actionStatus, 0L);
            actionsByStatus.add(new ActionStatusCountResponse(actionStatus.name(), count));
        }

        // 4. Workflow progress metrics
        PendingAssignmentsProjection pendingAssignments = dashboardQuery.countPendingAssignments(changeLeadId);
        long changesWithPending = pendingAssignments != null ? pendingAssignments.getChangesWithPending() : 0;
        long totalPendingAssignments = pendingAssignments != null ? pendingAssignments.getPendingAssignments() : 0;

        long changesReadyForExecution = dashboardQuery.countChangesReadyForExecution(changeLeadId);
        long changesWithAllActionsDone = dashboardQuery.countChangesWithAllActionsDone(changeLeadId);

        long actionsReadyForExecution = actionCounts.getOrDefault(ActionStatus.READY_FOR_EXECUTION, 0L);
        long actionsInProgress = actionCounts.getOrDefault(ActionStatus.IN_PROGRESS, 0L);
        long actionsDone = actionCounts.getOrDefault(ActionStatus.DONE, 0L);

        DashboardWorkflowResponse workflow = new DashboardWorkflowResponse(
                changesWithPending,
                totalPendingAssignments,
                changesReadyForExecution,
                changesWithAllActionsDone,
                actionsReadyForExecution,
                actionsInProgress,
                actionsDone
        );

        // 5. Recent Changes (server-bounded to 5, sorted newest first)
        List<DashboardRecentChangeProjection> recentProjections = dashboardQuery.findRecentChanges(changeLeadId, RECENT_CHANGES_LIMIT);
        List<RecentChangeResponse> recentChanges = new ArrayList<>();
        if (recentProjections != null) {
            for (DashboardRecentChangeProjection p : recentProjections) {
                recentChanges.add(new RecentChangeResponse(
                        p.getChangeKey(),
                        p.getTitle(),
                        p.getStatus() != null ? p.getStatus().name() : null,
                        p.getRiskLevel() != null ? p.getRiskLevel().name() : null,
                        p.getRiskScore(),
                        p.getCreatedAt(),
                        p.getActionCount(),
                        p.getAttachmentCount()
                ));
            }
        }

        return new ChangesDashboardResponse(
                totalChanges,
                activeChanges,
                changesByStatus,
                changesByRiskLevel,
                actionsByStatus,
                workflow,
                recentChanges
        );
    }
}
