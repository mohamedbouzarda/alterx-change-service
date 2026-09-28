package org.dxc.changeservice.change.features.queries.get_changes_dashboard.application;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.dtos.*;
import org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.port.out.IChangesDashboardQuery;
import org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.projections.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@DisplayName("GetChangesDashboardHandler application feature")
@ExtendWith(MockitoExtension.class)
class GetChangesDashboardHandlerTest {

    @Mock
    private IChangesDashboardQuery dashboardQuery;

    @InjectMocks
    private GetChangesDashboardHandler handler;

    @Test
    void given_empty_scoped_result_when_dashboard_requested_then_returns_zero_counts_with_all_enum_values_in_order() {
        String changeLeadId = "lead-empty";

        when(dashboardQuery.countChangesByStatus(changeLeadId)).thenReturn(Collections.emptyList());
        when(dashboardQuery.countChangesByRiskLevel(changeLeadId)).thenReturn(Collections.emptyList());
        when(dashboardQuery.countActionsByStatus(changeLeadId)).thenReturn(Collections.emptyList());
        when(dashboardQuery.countPendingAssignments(changeLeadId)).thenReturn(new TestPendingAssignmentsProjection(0, 0));
        when(dashboardQuery.countChangesReadyForExecution(changeLeadId)).thenReturn(0L);
        when(dashboardQuery.countChangesWithAllActionsDone(changeLeadId)).thenReturn(0L);
        when(dashboardQuery.findRecentChanges(changeLeadId, 5)).thenReturn(Collections.emptyList());

        ChangesDashboardResponse response = handler.handle(new GetChangesDashboardQuery(changeLeadId));

        assertThat(response.totalChanges()).isZero();
        assertThat(response.activeChanges()).isZero();

        // 1. Changes by status: all 8 enum values present in declaration order, with count 0
        assertThat(response.changesByStatus()).hasSize(ChangeStatus.values().length);
        for (int i = 0; i < ChangeStatus.values().length; i++) {
            ChangeStatus expectedStatus = ChangeStatus.values()[i];
            ChangeStatusCountResponse entry = response.changesByStatus().get(i);
            assertThat(entry.status()).isEqualTo(expectedStatus.name());
            assertThat(entry.count()).isZero();
        }

        // 2. Changes by risk level: all 4 enum values present in declaration order, with count 0
        assertThat(response.changesByRiskLevel()).hasSize(RiskLevel.values().length);
        for (int i = 0; i < RiskLevel.values().length; i++) {
            RiskLevel expectedRisk = RiskLevel.values()[i];
            ChangeRiskLevelCountResponse entry = response.changesByRiskLevel().get(i);
            assertThat(entry.riskLevel()).isEqualTo(expectedRisk.name());
            assertThat(entry.count()).isZero();
        }

        // 3. Actions by status: all 7 enum values present in declaration order, with count 0
        assertThat(response.actionsByStatus()).hasSize(ActionStatus.values().length);
        for (int i = 0; i < ActionStatus.values().length; i++) {
            ActionStatus expectedActionStatus = ActionStatus.values()[i];
            ActionStatusCountResponse entry = response.actionsByStatus().get(i);
            assertThat(entry.status()).isEqualTo(expectedActionStatus.name());
            assertThat(entry.count()).isZero();
        }

        // 4. Workflow metrics all zero
        assertThat(response.workflow().changesWithPendingTeamLeadAssignments()).isZero();
        assertThat(response.workflow().pendingTeamLeadAssignments()).isZero();
        assertThat(response.workflow().changesReadyForExecution()).isZero();
        assertThat(response.workflow().changesWithAllActionsDone()).isZero();
        assertThat(response.workflow().actionsReadyForExecution()).isZero();
        assertThat(response.workflow().actionsInProgress()).isZero();
        assertThat(response.workflow().actionsDone()).isZero();

        // 5. Recent changes empty
        assertThat(response.recentChanges()).isEmpty();
    }

    @Test
    void given_changes_with_completed_and_cancelled_when_active_changes_computed_then_they_are_excluded() {
        String changeLeadId = "lead-1";

        List<ChangeStatusCountProjection> statusProjections = List.of(
                new TestChangeStatusCountProjection(ChangeStatus.DRAFT, 3),
                new TestChangeStatusCountProjection(ChangeStatus.TEAM_REVIEW, 2),
                new TestChangeStatusCountProjection(ChangeStatus.IN_PROGRESS, 1),
                new TestChangeStatusCountProjection(ChangeStatus.COMPLETED, 4),
                new TestChangeStatusCountProjection(ChangeStatus.CANCELLED, 2)
        );

        when(dashboardQuery.countChangesByStatus(changeLeadId)).thenReturn(statusProjections);
        when(dashboardQuery.countChangesByRiskLevel(changeLeadId)).thenReturn(Collections.emptyList());
        when(dashboardQuery.countActionsByStatus(changeLeadId)).thenReturn(Collections.emptyList());
        when(dashboardQuery.countPendingAssignments(changeLeadId)).thenReturn(new TestPendingAssignmentsProjection(0, 0));
        when(dashboardQuery.countChangesReadyForExecution(changeLeadId)).thenReturn(0L);
        when(dashboardQuery.countChangesWithAllActionsDone(changeLeadId)).thenReturn(0L);
        when(dashboardQuery.findRecentChanges(changeLeadId, 5)).thenReturn(Collections.emptyList());

        ChangesDashboardResponse response = handler.handle(new GetChangesDashboardQuery(changeLeadId));

        // totalChanges = 3 + 2 + 1 + 4 + 2 = 12
        assertThat(response.totalChanges()).isEqualTo(12);
        // activeChanges = 3 (DRAFT) + 2 (TEAM_REVIEW) + 1 (IN_PROGRESS) = 6 (excludes COMPLETED and CANCELLED)
        assertThat(response.activeChanges()).isEqualTo(6);
    }

    @Test
    void given_actions_distribution_when_workflow_metrics_mapped_then_action_counts_match_status_counts() {
        String changeLeadId = "lead-actions";

        List<ActionStatusCountProjection> actionProjections = List.of(
                new TestActionStatusCountProjection(ActionStatus.DRAFT, 1),
                new TestActionStatusCountProjection(ActionStatus.IN_REVIEW, 3),
                new TestActionStatusCountProjection(ActionStatus.READY_FOR_EXECUTION, 5),
                new TestActionStatusCountProjection(ActionStatus.IN_PROGRESS, 2),
                new TestActionStatusCountProjection(ActionStatus.DONE, 7)
        );

        when(dashboardQuery.countChangesByStatus(changeLeadId)).thenReturn(Collections.emptyList());
        when(dashboardQuery.countChangesByRiskLevel(changeLeadId)).thenReturn(Collections.emptyList());
        when(dashboardQuery.countActionsByStatus(changeLeadId)).thenReturn(actionProjections);
        when(dashboardQuery.countPendingAssignments(changeLeadId)).thenReturn(new TestPendingAssignmentsProjection(2, 4));
        when(dashboardQuery.countChangesReadyForExecution(changeLeadId)).thenReturn(2L);
        when(dashboardQuery.countChangesWithAllActionsDone(changeLeadId)).thenReturn(3L);
        when(dashboardQuery.findRecentChanges(changeLeadId, 5)).thenReturn(Collections.emptyList());

        ChangesDashboardResponse response = handler.handle(new GetChangesDashboardQuery(changeLeadId));

        assertThat(response.workflow().changesWithPendingTeamLeadAssignments()).isEqualTo(2);
        assertThat(response.workflow().pendingTeamLeadAssignments()).isEqualTo(4);
        assertThat(response.workflow().changesReadyForExecution()).isEqualTo(2);
        assertThat(response.workflow().changesWithAllActionsDone()).isEqualTo(3);
        assertThat(response.workflow().actionsReadyForExecution()).isEqualTo(5);
        assertThat(response.workflow().actionsInProgress()).isEqualTo(2);
        assertThat(response.workflow().actionsDone()).isEqualTo(7);
    }

    @Test
    void given_recent_changes_when_dashboard_requested_then_recent_changes_are_mapped_without_uuids() {
        String changeLeadId = "lead-recent";

        Instant now = Instant.parse("2026-09-28T10:00:00Z");
        List<DashboardRecentChangeProjection> recent = List.of(
                new TestRecentChangeProjection("CHG-202609-0005", "Fifth", ChangeStatus.IN_PROGRESS, RiskLevel.HIGH, 12, now.minusSeconds(10), 3, 1),
                new TestRecentChangeProjection("CHG-202609-0004", "Fourth", ChangeStatus.TEAM_REVIEW, RiskLevel.MEDIUM, 6, now.minusSeconds(20), 2, 0),
                new TestRecentChangeProjection("CHG-202609-0003", "Third", ChangeStatus.DRAFT, RiskLevel.LOW, 2, now.minusSeconds(30), 0, 0)
        );

        when(dashboardQuery.countChangesByStatus(changeLeadId)).thenReturn(Collections.emptyList());
        when(dashboardQuery.countChangesByRiskLevel(changeLeadId)).thenReturn(Collections.emptyList());
        when(dashboardQuery.countActionsByStatus(changeLeadId)).thenReturn(Collections.emptyList());
        when(dashboardQuery.countPendingAssignments(changeLeadId)).thenReturn(new TestPendingAssignmentsProjection(0, 0));
        when(dashboardQuery.countChangesReadyForExecution(changeLeadId)).thenReturn(0L);
        when(dashboardQuery.countChangesWithAllActionsDone(changeLeadId)).thenReturn(0L);
        when(dashboardQuery.findRecentChanges(changeLeadId, 5)).thenReturn(recent);

        ChangesDashboardResponse response = handler.handle(new GetChangesDashboardQuery(changeLeadId));

        assertThat(response.recentChanges()).hasSize(3);
        RecentChangeResponse first = response.recentChanges().get(0);
        assertThat(first.key()).isEqualTo("CHG-202609-0005");
        assertThat(first.title()).isEqualTo("Fifth");
        assertThat(first.status()).isEqualTo("IN_PROGRESS");
        assertThat(first.riskLevel()).isEqualTo("HIGH");
        assertThat(first.riskScore()).isEqualTo(12);
        assertThat(first.createdAt()).isEqualTo(now.minusSeconds(10));
        assertThat(first.actionCount()).isEqualTo(3);
        assertThat(first.attachmentCount()).isEqualTo(1);
    }

    private record TestChangeStatusCountProjection(ChangeStatus status, long count) implements ChangeStatusCountProjection {
        @Override public ChangeStatus getStatus() { return status; }
        @Override public long getCount() { return count; }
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
            long actionCount,
            long attachmentCount
    ) implements DashboardRecentChangeProjection {
        @Override public String getChangeKey() { return changeKey; }
        @Override public String getTitle() { return title; }
        @Override public ChangeStatus getStatus() { return status; }
        @Override public RiskLevel getRiskLevel() { return riskLevel; }
        @Override public int getRiskScore() { return riskScore; }
        @Override public Instant getCreatedAt() { return createdAt; }
        @Override public long getActionCount() { return actionCount; }
        @Override public long getAttachmentCount() { return attachmentCount; }
    }
}
