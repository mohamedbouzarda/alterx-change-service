package org.dxc.changeservice.change.features.queries.get_changes_dashboard.application;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.dtos.*;
import org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.port.out.IChangesDashboardQuery;
import org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.projections.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("GetChangesDashboardHandler application feature")
@ExtendWith(MockitoExtension.class)
class GetChangesDashboardHandlerTest {

    private static final String LEAD = "lead-1";
    private static final Instant NOW = Instant.parse("2026-09-30T10:00:00Z"); // Wednesday, ISO week of 2026-09-28

    @Mock
    private IChangesDashboardQuery dashboardQuery;

    private GetChangesDashboardHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GetChangesDashboardHandler(dashboardQuery, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    private void stubEmptyExcept() {
        lenient().when(dashboardQuery.countChangesByStatusAndRisk(LEAD)).thenReturn(Collections.emptyList());
        lenient().when(dashboardQuery.countActionsByStatus(LEAD)).thenReturn(Collections.emptyList());
        lenient().when(dashboardQuery.countPendingAssignments(LEAD)).thenReturn(new TestPendingAssignmentsProjection(0, 0));
        lenient().when(dashboardQuery.countChangesReadyForExecution(LEAD)).thenReturn(0L);
        lenient().when(dashboardQuery.countChangesReadyToComplete(LEAD)).thenReturn(0L);
        lenient().when(dashboardQuery.findRecentChanges(LEAD, 5)).thenReturn(Collections.emptyList());
        lenient().when(dashboardQuery.findCreationInstantsSince(eq(LEAD), any())).thenReturn(Collections.emptyList());
    }

    @Test
    void given_empty_scoped_result_when_dashboard_requested_then_returns_zero_filled_distributions_in_declaration_order() {
        stubEmptyExcept();

        ChangesDashboardResponse response = handler.handle(new GetChangesDashboardQuery(LEAD));

        assertThat(response.totalChanges()).isZero();
        assertThat(response.activeChanges()).isZero();
        assertThat(response.atRiskActiveChanges()).isZero();
        assertThat(response.averageActiveRiskScore()).isZero();

        assertThat(response.changesByStatus()).hasSize(ChangeStatus.values().length);
        for (int i = 0; i < ChangeStatus.values().length; i++) {
            ChangeStatusCountResponse entry = response.changesByStatus().get(i);
            assertThat(entry.status()).isEqualTo(ChangeStatus.values()[i].name());
            assertThat(entry.count()).isZero();
            assertThat(entry.byRisk()).extracting(ChangeRiskLevelCountResponse::riskLevel)
                    .containsExactly("LOW", "MEDIUM", "HIGH", "CRITICAL");
        }
        assertThat(response.changesByRiskLevel()).extracting(ChangeRiskLevelCountResponse::riskLevel)
                .containsExactly("LOW", "MEDIUM", "HIGH", "CRITICAL");
        assertThat(response.actionsByStatus()).hasSize(ActionStatus.values().length);
        assertThat(response.workflow().pendingTeamLeadAssignments()).isZero();
        assertThat(response.recentChanges()).isEmpty();
        assertThat(response.weeklyCreations()).hasSize(8);
        assertThat(response.weeklyCreations()).allMatch(week -> week.count() == 0);
    }

    @Test
    void given_matrix_when_computed_then_totals_active_at_risk_and_average_ignore_completed_and_cancelled() {
        when(dashboardQuery.countChangesByStatusAndRisk(LEAD)).thenReturn(List.of(
                new TestCell(ChangeStatus.DRAFT, RiskLevel.LOW, 3, 6),
                new TestCell(ChangeStatus.TEAM_REVIEW, RiskLevel.HIGH, 2, 24),
                new TestCell(ChangeStatus.IN_PROGRESS, RiskLevel.CRITICAL, 1, 20),
                new TestCell(ChangeStatus.COMPLETED, RiskLevel.CRITICAL, 4, 80),
                new TestCell(ChangeStatus.CANCELLED, RiskLevel.MEDIUM, 2, 12)
        ));
        stubEmptyExcept();
        when(dashboardQuery.countChangesByStatusAndRisk(LEAD)).thenReturn(List.of(
                new TestCell(ChangeStatus.DRAFT, RiskLevel.LOW, 3, 6),
                new TestCell(ChangeStatus.TEAM_REVIEW, RiskLevel.HIGH, 2, 24),
                new TestCell(ChangeStatus.IN_PROGRESS, RiskLevel.CRITICAL, 1, 20),
                new TestCell(ChangeStatus.COMPLETED, RiskLevel.CRITICAL, 4, 80),
                new TestCell(ChangeStatus.CANCELLED, RiskLevel.MEDIUM, 2, 12)
        ));

        ChangesDashboardResponse response = handler.handle(new GetChangesDashboardQuery(LEAD));

        assertThat(response.totalChanges()).isEqualTo(12);
        assertThat(response.activeChanges()).isEqualTo(6);
        assertThat(response.atRiskActiveChanges()).isEqualTo(3); // 2 HIGH + 1 CRITICAL, completed ones excluded
        assertThat(response.averageActiveRiskScore()).isEqualTo(8.3); // (6 + 24 + 20) / 6 = 8.33
        assertThat(response.changesByRiskLevel()).extracting(ChangeRiskLevelCountResponse::count)
                .containsExactly(3L, 2L, 2L, 5L);
        ChangeStatusCountResponse teamReview = response.changesByStatus().get(ChangeStatus.TEAM_REVIEW.ordinal());
        assertThat(teamReview.count()).isEqualTo(2);
        assertThat(teamReview.byRisk().get(RiskLevel.HIGH.ordinal()).count()).isEqualTo(2);
    }

    @Test
    void given_null_or_incomplete_cells_when_computed_then_they_are_skipped() {
        stubEmptyExcept();
        when(dashboardQuery.countChangesByStatusAndRisk(LEAD)).thenReturn(List.of(
                new TestCell(null, RiskLevel.LOW, 9, 9),
                new TestCell(ChangeStatus.DRAFT, null, 9, 9),
                new TestCell(ChangeStatus.DRAFT, RiskLevel.LOW, 1, 2)
        ));

        ChangesDashboardResponse response = handler.handle(new GetChangesDashboardQuery(LEAD));

        assertThat(response.totalChanges()).isEqualTo(1);
    }

    @Test
    void given_actions_and_pending_assignments_when_workflow_mapped_then_counts_pass_through() {
        stubEmptyExcept();
        when(dashboardQuery.countActionsByStatus(LEAD)).thenReturn(List.of(
                new TestActionStatusCountProjection(ActionStatus.IN_REVIEW, 3),
                new TestActionStatusCountProjection(ActionStatus.DONE, 7),
                new TestActionStatusCountProjection(null, 99)
        ));
        when(dashboardQuery.countPendingAssignments(LEAD)).thenReturn(new TestPendingAssignmentsProjection(2, 4));
        when(dashboardQuery.countChangesReadyForExecution(LEAD)).thenReturn(2L);
        when(dashboardQuery.countChangesReadyToComplete(LEAD)).thenReturn(3L);

        ChangesDashboardResponse response = handler.handle(new GetChangesDashboardQuery(LEAD));

        assertThat(response.workflow().changesWithPendingTeamLeadAssignments()).isEqualTo(2);
        assertThat(response.workflow().pendingTeamLeadAssignments()).isEqualTo(4);
        assertThat(response.workflow().changesReadyForExecution()).isEqualTo(2);
        assertThat(response.workflow().changesReadyToComplete()).isEqualTo(3);
        assertThat(response.actionsByStatus().get(ActionStatus.IN_REVIEW.ordinal()).count()).isEqualTo(3);
        assertThat(response.actionsByStatus().get(ActionStatus.DONE.ordinal()).count()).isEqualTo(7);
    }

    @Test
    void given_creation_instants_when_trend_built_then_weeks_are_zero_filled_monday_based_and_bounded() {
        stubEmptyExcept();
        when(dashboardQuery.findCreationInstantsSince(eq(LEAD), any())).thenReturn(Arrays.asList(
                Instant.parse("2026-09-28T00:00:00Z"), // Monday of the current week
                Instant.parse("2026-09-30T09:00:00Z"), // same week
                Instant.parse("2026-09-27T23:59:59Z"), // Sunday of previous week
                Instant.parse("2026-08-10T12:00:00Z"), // first bucket (2026-08-10)
                Instant.parse("2026-08-02T12:00:00Z"), // before the window: ignored
                null
        ));

        ChangesDashboardResponse response = handler.handle(new GetChangesDashboardQuery(LEAD));

        List<WeeklyChangeCreationResponse> weeks = response.weeklyCreations();
        assertThat(weeks).extracting(WeeklyChangeCreationResponse::weekStart).containsExactly(
                "2026-08-10", "2026-08-17", "2026-08-24", "2026-08-31",
                "2026-09-07", "2026-09-14", "2026-09-21", "2026-09-28");
        assertThat(weeks).extracting(WeeklyChangeCreationResponse::count).containsExactly(1L, 0L, 0L, 0L, 0L, 0L, 1L, 2L);
        ArgumentCaptor<Instant> since = ArgumentCaptor.forClass(Instant.class);
        verify(dashboardQuery).findCreationInstantsSince(eq(LEAD), since.capture());
        assertThat(since.getValue()).isEqualTo(Instant.parse("2026-08-10T00:00:00Z"));
    }

    @Test
    void given_recent_changes_when_dashboard_requested_then_they_are_mapped_with_last_activity_fallback() {
        stubEmptyExcept();
        Instant created = NOW.minusSeconds(100);
        when(dashboardQuery.findRecentChanges(LEAD, 5)).thenReturn(List.of(
                new TestRecentChangeProjection("CHG-202609-0005", "Fifth", ChangeStatus.IN_PROGRESS, RiskLevel.HIGH, 12, created, NOW.minusSeconds(10), 3, 1),
                new TestRecentChangeProjection("CHG-202609-0004", "Fourth", ChangeStatus.TEAM_REVIEW, RiskLevel.MEDIUM, 6, created, null, 2, 0),
                new TestRecentChangeProjection("CHG-202609-0003", "Third", null, null, 2, created, created, 0, 0)
        ));

        ChangesDashboardResponse response = handler.handle(new GetChangesDashboardQuery(LEAD));

        assertThat(response.recentChanges()).hasSize(3);
        RecentChangeResponse first = response.recentChanges().get(0);
        assertThat(first.key()).isEqualTo("CHG-202609-0005");
        assertThat(first.status()).isEqualTo("IN_PROGRESS");
        assertThat(first.riskLevel()).isEqualTo("HIGH");
        assertThat(first.riskScore()).isEqualTo(12);
        assertThat(first.createdAt()).isEqualTo(created);
        assertThat(first.lastActivityAt()).isEqualTo(NOW.minusSeconds(10));
        assertThat(first.actionCount()).isEqualTo(3);
        assertThat(first.attachmentCount()).isEqualTo(1);
        assertThat(response.recentChanges().get(1).lastActivityAt()).isEqualTo(created);
        assertThat(response.recentChanges().get(2).status()).isNull();
    }

    @Test
    void given_null_collaborator_results_when_dashboard_requested_then_defaults_are_used() {
        when(dashboardQuery.countChangesByStatusAndRisk(LEAD)).thenReturn(null);
        when(dashboardQuery.countActionsByStatus(LEAD)).thenReturn(null);
        when(dashboardQuery.countPendingAssignments(LEAD)).thenReturn(null);
        when(dashboardQuery.findRecentChanges(LEAD, 5)).thenReturn(null);
        when(dashboardQuery.findCreationInstantsSince(eq(LEAD), any())).thenReturn(null);

        ChangesDashboardResponse response = handler.handle(new GetChangesDashboardQuery(LEAD));

        assertThat(response.totalChanges()).isZero();
        assertThat(response.workflow().pendingTeamLeadAssignments()).isZero();
        assertThat(response.recentChanges()).isEmpty();
        assertThat(response.weeklyCreations()).hasSize(8);
    }

    private record TestCell(ChangeStatus status, RiskLevel riskLevel, long count, long riskScoreSum) implements ChangeStatusRiskCountProjection {
        @Override public ChangeStatus getStatus() { return status; }
        @Override public RiskLevel getRiskLevel() { return riskLevel; }
        @Override public long getCount() { return count; }
        @Override public long getRiskScoreSum() { return riskScoreSum; }
    }

    private record TestActionStatusCountProjection(ActionStatus status, long count) implements ActionStatusCountProjection {
        @Override public ActionStatus getStatus() { return status; }
        @Override public long getCount() { return count; }
    }

    private record TestPendingAssignmentsProjection(long changesWithPending, long pendingAssignments) implements PendingAssignmentsProjection {
        @Override public long getChangesWithPending() { return changesWithPending; }
        @Override public long getPendingAssignments() { return pendingAssignments; }
    }

    private record TestRecentChangeProjection(
            String changeKey,
            String title,
            ChangeStatus status,
            RiskLevel riskLevel,
            int riskScore,
            Instant createdAt,
            Instant lastActivityAt,
            long actionCount,
            long attachmentCount
    ) implements DashboardRecentChangeProjection {
        @Override public String getChangeKey() { return changeKey; }
        @Override public String getTitle() { return title; }
        @Override public ChangeStatus getStatus() { return status; }
        @Override public RiskLevel getRiskLevel() { return riskLevel; }
        @Override public int getRiskScore() { return riskScore; }
        @Override public Instant getCreatedAt() { return createdAt; }
        @Override public Instant getLastActivityAt() { return lastActivityAt; }
        @Override public long getActionCount() { return actionCount; }
        @Override public long getAttachmentCount() { return attachmentCount; }
    }
}
