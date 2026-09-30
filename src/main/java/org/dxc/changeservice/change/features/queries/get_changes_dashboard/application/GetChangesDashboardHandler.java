package org.dxc.changeservice.change.features.queries.get_changes_dashboard.application;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.dtos.*;
import org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.port.in.IGetChangesDashboardHandler;
import org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.port.out.IChangesDashboardQuery;
import org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.projections.*;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Application query handler computing the Changes dashboard snapshot for an authenticated Change Lead.
 */
public class GetChangesDashboardHandler implements IGetChangesDashboardHandler {

    private static final int RECENT_CHANGES_LIMIT = 5;
    private static final int TREND_WEEKS = 8;

    private final IChangesDashboardQuery dashboardQuery;
    private final Clock clock;

    public GetChangesDashboardHandler(IChangesDashboardQuery dashboardQuery, Clock clock) {
        this.dashboardQuery = Objects.requireNonNull(dashboardQuery, "dashboardQuery must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Override
    public ChangesDashboardResponse handle(GetChangesDashboardQuery query) {
        String changeLeadId = query.changeLeadId();

        // 1. Changes by status x risk: one grouped read feeds every change-level figure.
        Map<ChangeStatus, Map<RiskLevel, Long>> matrix = new EnumMap<>(ChangeStatus.class);
        Map<RiskLevel, Long> riskTotals = new EnumMap<>(RiskLevel.class);
        long activeRiskScoreSum = 0;
        long totalChanges = 0;
        long activeChanges = 0;
        long atRiskActiveChanges = 0;

        List<ChangeStatusRiskCountProjection> cells = dashboardQuery.countChangesByStatusAndRisk(changeLeadId);
        if (cells != null) {
            for (ChangeStatusRiskCountProjection cell : cells) {
                if (cell.getStatus() == null || cell.getRiskLevel() == null) {
                    continue;
                }
                matrix.computeIfAbsent(cell.getStatus(), status -> new EnumMap<>(RiskLevel.class))
                        .merge(cell.getRiskLevel(), cell.getCount(), Long::sum);
                riskTotals.merge(cell.getRiskLevel(), cell.getCount(), Long::sum);
                totalChanges += cell.getCount();
                if (isActive(cell.getStatus())) {
                    activeChanges += cell.getCount();
                    activeRiskScoreSum += cell.getRiskScoreSum();
                    if (cell.getRiskLevel() == RiskLevel.HIGH || cell.getRiskLevel() == RiskLevel.CRITICAL) {
                        atRiskActiveChanges += cell.getCount();
                    }
                }
            }
        }

        List<ChangeStatusCountResponse> changesByStatus = new ArrayList<>(ChangeStatus.values().length);
        for (ChangeStatus status : ChangeStatus.values()) {
            Map<RiskLevel, Long> byRisk = matrix.getOrDefault(status, Map.of());
            List<ChangeRiskLevelCountResponse> riskBreakdown = new ArrayList<>(RiskLevel.values().length);
            long statusCount = 0;
            for (RiskLevel riskLevel : RiskLevel.values()) {
                long count = byRisk.getOrDefault(riskLevel, 0L);
                riskBreakdown.add(new ChangeRiskLevelCountResponse(riskLevel.name(), count));
                statusCount += count;
            }
            changesByStatus.add(new ChangeStatusCountResponse(status.name(), statusCount, riskBreakdown));
        }

        // 2. Changes by risk level
        List<ChangeRiskLevelCountResponse> changesByRiskLevel = new ArrayList<>(RiskLevel.values().length);
        for (RiskLevel riskLevel : RiskLevel.values()) {
            changesByRiskLevel.add(new ChangeRiskLevelCountResponse(riskLevel.name(), riskTotals.getOrDefault(riskLevel, 0L)));
        }
        double averageActiveRiskScore = activeChanges == 0
                ? 0.0
                : Math.round((double) activeRiskScoreSum / activeChanges * 10.0) / 10.0;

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
            actionsByStatus.add(new ActionStatusCountResponse(actionStatus.name(), actionCounts.getOrDefault(actionStatus, 0L)));
        }

        // 4. Review workflow readiness metrics
        PendingAssignmentsProjection pendingAssignments = dashboardQuery.countPendingAssignments(changeLeadId);
        DashboardWorkflowResponse workflow = new DashboardWorkflowResponse(
                pendingAssignments != null ? pendingAssignments.getChangesWithPending() : 0,
                pendingAssignments != null ? pendingAssignments.getPendingAssignments() : 0,
                dashboardQuery.countChangesReadyForExecution(changeLeadId),
                dashboardQuery.countChangesReadyToComplete(changeLeadId)
        );

        // 5. Weekly creation trend (oldest first, zero-filled)
        List<WeeklyChangeCreationResponse> weeklyCreations = buildWeeklyCreations(changeLeadId);

        // 6. Recent activity (server-bounded to 5, newest activity first)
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
                        p.getLastActivityAt() != null ? p.getLastActivityAt() : p.getCreatedAt(),
                        p.getActionCount(),
                        p.getAttachmentCount()
                ));
            }
        }

        return new ChangesDashboardResponse(
                totalChanges,
                activeChanges,
                atRiskActiveChanges,
                averageActiveRiskScore,
                changesByStatus,
                changesByRiskLevel,
                actionsByStatus,
                workflow,
                weeklyCreations,
                recentChanges
        );
    }

    private static boolean isActive(ChangeStatus status) {
        return status != ChangeStatus.COMPLETED && status != ChangeStatus.CANCELLED;
    }

    /**
     * Buckets creation instants into the last {@link #TREND_WEEKS} ISO weeks (Monday start, UTC),
     * including the current partial week, so the UI can plot a gap-free series.
     */
    private List<WeeklyChangeCreationResponse> buildWeeklyCreations(String changeLeadId) {
        LocalDate currentWeekStart = LocalDate.now(clock.withZone(ZoneOffset.UTC))
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate firstWeekStart = currentWeekStart.minusWeeks(TREND_WEEKS - 1L);
        Instant since = firstWeekStart.atStartOfDay(ZoneOffset.UTC).toInstant();

        long[] counts = new long[TREND_WEEKS];
        List<Instant> createdAts = dashboardQuery.findCreationInstantsSince(changeLeadId, since);
        if (createdAts != null) {
            for (Instant createdAt : createdAts) {
                if (createdAt == null) {
                    continue;
                }
                LocalDate weekStart = createdAt.atZone(ZoneOffset.UTC).toLocalDate()
                        .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                long index = ChronoUnit.WEEKS.between(firstWeekStart, weekStart);
                if (index >= 0 && index < TREND_WEEKS) {
                    counts[(int) index]++;
                }
            }
        }

        List<WeeklyChangeCreationResponse> weeks = new ArrayList<>(TREND_WEEKS);
        for (int i = 0; i < TREND_WEEKS; i++) {
            weeks.add(new WeeklyChangeCreationResponse(firstWeekStart.plusWeeks(i).toString(), counts[i]));
        }
        return weeks;
    }
}
