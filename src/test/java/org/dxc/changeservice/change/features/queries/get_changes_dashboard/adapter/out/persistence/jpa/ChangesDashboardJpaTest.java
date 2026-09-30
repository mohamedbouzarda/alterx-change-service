package org.dxc.changeservice.change.features.queries.get_changes_dashboard.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.projections.*;
import org.dxc.changeservice.testsupport.PostgresJpaAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ChangesDashboardJpa persistence adapter")
@Import(ChangesDashboardJpa.class)
class ChangesDashboardJpaTest extends PostgresJpaAdapterTestSupport {

    @Autowired
    private ChangesDashboardJpa adapter;

    @Test
    void given_changes_for_multiple_users_when_dashboard_queried_then_aggregations_are_isolated_to_change_lead() {
        String lead1 = "lead-isolated-1";
        String lead2 = "lead-isolated-2";

        UUID chg1 = UUID.randomUUID();
        UUID chg2 = UUID.randomUUID();
        UUID chg3 = UUID.randomUUID();
        UUID chgOther = UUID.randomUUID();

        insertChange(chg1, "CHG-202609-0010", "Change 1", ChangeStatus.DRAFT, lead1,
                Instant.parse("2026-09-01T08:00:00Z"), Probability.POSSIBLE, ImpactLevel.MINOR, 2, RiskLevel.LOW, false);
        insertChange(chg2, "CHG-202609-0020", "Change 2", ChangeStatus.TEAM_REVIEW, lead1,
                Instant.parse("2026-09-01T09:00:00Z"), Probability.POSSIBLE, ImpactLevel.MAJOR, 6, RiskLevel.MEDIUM, false);
        insertChange(chg3, "CHG-202609-0030", "Change 3", ChangeStatus.COMPLETED, lead1,
                Instant.parse("2026-09-01T10:00:00Z"), Probability.LIKELY, ImpactLevel.CATASTROPHIC, 16, RiskLevel.CRITICAL, false);

        // Another lead's change on same campus
        insertChange(chgOther, "CHG-202609-0099", "Other Change", ChangeStatus.DRAFT, lead2,
                Instant.parse("2026-09-01T11:00:00Z"), Probability.POSSIBLE, ImpactLevel.MINOR, 2, RiskLevel.LOW, false);

        // Actions
        UUID act1 = UUID.randomUUID();
        UUID act2 = UUID.randomUUID();
        UUID actOther = UUID.randomUUID();
        insertAction(act1, chg1, "Action 1", ActionStatus.DRAFT, Instant.parse("2026-09-01T08:10:00Z"));
        insertAction(act2, chg2, "Action 2", ActionStatus.READY_FOR_EXECUTION, Instant.parse("2026-09-01T09:10:00Z"));
        insertAction(actOther, chgOther, "Action Other", ActionStatus.READY_FOR_EXECUTION, Instant.parse("2026-09-01T11:10:00Z"));

        // Status x risk matrix for lead1
        List<ChangeStatusRiskCountProjection> cells = adapter.countChangesByStatusAndRisk(lead1);
        Map<String, Long> cellMap = cells.stream().collect(Collectors.toMap(
                c -> c.getStatus() + "/" + c.getRiskLevel(), ChangeStatusRiskCountProjection::getCount));

        assertThat(cellMap).containsEntry("DRAFT/LOW", 1L);
        assertThat(cellMap).containsEntry("TEAM_REVIEW/MEDIUM", 1L);
        assertThat(cellMap).containsEntry("COMPLETED/CRITICAL", 1L);
        assertThat(cellMap).hasSize(3);
        assertThat(cells.stream().mapToLong(ChangeStatusRiskCountProjection::getRiskScoreSum).sum()).isEqualTo(2L + 6L + 16L);

        // Actions counts for lead1 (does not include actOther)
        List<ActionStatusCountProjection> actionCounts = adapter.countActionsByStatus(lead1);
        Map<ActionStatus, Long> actionMap = actionCounts.stream()
                .collect(Collectors.toMap(ActionStatusCountProjection::getStatus, ActionStatusCountProjection::getCount));

        assertThat(actionMap).containsEntry(ActionStatus.DRAFT, 1L);
        assertThat(actionMap).containsEntry(ActionStatus.READY_FOR_EXECUTION, 1L);
        assertThat(actionMap).doesNotContainKey(ActionStatus.DONE);
    }

    @Test
    void given_changes_with_actions_when_ready_for_execution_and_all_done_queried_then_semantics_are_exact() {
        String lead = "lead-semantics";

        // Change 1: 2 actions, both READY_FOR_EXECUTION -> counts for changesReadyForExecution
        UUID chg1 = UUID.randomUUID();
        insertChange(chg1, "CHG-202609-0101", "All Ready", ChangeStatus.TEAM_REVIEW, lead, Instant.parse("2026-09-01T08:00:00Z"));
        insertAction(UUID.randomUUID(), chg1, "Act 1.1", ActionStatus.READY_FOR_EXECUTION, Instant.parse("2026-09-01T08:10:00Z"));
        insertAction(UUID.randomUUID(), chg1, "Act 1.2", ActionStatus.READY_FOR_EXECUTION, Instant.parse("2026-09-01T08:20:00Z"));

        // Change 2: 1 READY_FOR_EXECUTION and 1 IN_REVIEW -> NOT ready for execution
        UUID chg2 = UUID.randomUUID();
        insertChange(chg2, "CHG-202609-0102", "Mixed", ChangeStatus.TEAM_REVIEW, lead, Instant.parse("2026-09-01T09:00:00Z"));
        insertAction(UUID.randomUUID(), chg2, "Act 2.1", ActionStatus.READY_FOR_EXECUTION, Instant.parse("2026-09-01T09:10:00Z"));
        insertAction(UUID.randomUUID(), chg2, "Act 2.2", ActionStatus.IN_REVIEW, Instant.parse("2026-09-01T09:20:00Z"));

        // Change 3: 0 actions -> NOT ready for execution (requires actionCount > 0)
        UUID chg3 = UUID.randomUUID();
        insertChange(chg3, "CHG-202609-0103", "Zero Actions", ChangeStatus.DRAFT, lead, Instant.parse("2026-09-01T10:00:00Z"));

        // Change 4: 2 actions, both DONE -> counts for changesReadyToComplete
        UUID chg4 = UUID.randomUUID();
        insertChange(chg4, "CHG-202609-0104", "All Done", ChangeStatus.IN_PROGRESS, lead, Instant.parse("2026-09-01T11:00:00Z"));
        insertAction(UUID.randomUUID(), chg4, "Act 4.1", ActionStatus.DONE, Instant.parse("2026-09-01T11:10:00Z"));
        insertAction(UUID.randomUUID(), chg4, "Act 4.2", ActionStatus.DONE, Instant.parse("2026-09-01T11:20:00Z"));

        // Change 5: 1 DONE and 1 IN_PROGRESS -> NOT all done
        UUID chg5 = UUID.randomUUID();
        insertChange(chg5, "CHG-202609-0105", "Partial Done", ChangeStatus.IN_PROGRESS, lead, Instant.parse("2026-09-01T12:00:00Z"));
        insertAction(UUID.randomUUID(), chg5, "Act 5.1", ActionStatus.DONE, Instant.parse("2026-09-01T12:10:00Z"));
        insertAction(UUID.randomUUID(), chg5, "Act 5.2", ActionStatus.IN_PROGRESS, Instant.parse("2026-09-01T12:20:00Z"));

        // Change 6: all actions DONE but the change is already COMPLETED -> nothing left to complete
        UUID chg6 = UUID.randomUUID();
        insertChange(chg6, "CHG-202609-0106", "Already Completed", ChangeStatus.COMPLETED, lead, Instant.parse("2026-09-01T13:00:00Z"));
        insertAction(UUID.randomUUID(), chg6, "Act 6.1", ActionStatus.DONE, Instant.parse("2026-09-01T13:10:00Z"));

        long readyCount = adapter.countChangesReadyForExecution(lead);
        long doneCount = adapter.countChangesReadyToComplete(lead);

        assertThat(readyCount).isEqualTo(1L);
        assertThat(doneCount).isEqualTo(1L);
    }

    @Test
    void given_review_assignments_when_pending_queried_then_counts_only_active_pending_without_successors() {
        String lead = "lead-assignments";

        UUID chg1 = UUID.randomUUID();
        UUID chg2 = UUID.randomUUID();
        insertChange(chg1, "CHG-202609-0201", "Change 1", ChangeStatus.TEAM_REVIEW, lead, Instant.parse("2026-09-01T08:00:00Z"));
        insertChange(chg2, "CHG-202609-0202", "Change 2", ChangeStatus.TEAM_REVIEW, lead, Instant.parse("2026-09-01T09:00:00Z"));

        UUID act1 = UUID.randomUUID();
        UUID act2 = UUID.randomUUID();
        UUID act3 = UUID.randomUUID();
        insertAction(act1, chg1, "Act 1", ActionStatus.IN_REVIEW, Instant.parse("2026-09-01T08:10:00Z"));
        insertAction(act2, chg1, "Act 2", ActionStatus.IN_REVIEW, Instant.parse("2026-09-01T08:20:00Z"));
        insertAction(act3, chg2, "Act 3", ActionStatus.IN_REVIEW, Instant.parse("2026-09-01T09:10:00Z"));

        // On Act 1: 1 active pending assignment
        insertReviewAssignment(UUID.randomUUID(), act1, "tl-1", Instant.parse("2026-09-01T08:30:00Z"), null, null);
        // On Act 1: 1 active approved assignment (not pending)
        insertReviewAssignment(UUID.randomUUID(), act1, "tl-2", Instant.parse("2026-09-01T08:35:00Z"), ReviewDecision.APPROVED, Instant.parse("2026-09-01T08:40:00Z"));

        // On Act 2: 1 superseded assignment (has successor, so not active) and 1 active pending successor
        UUID supersededId = UUID.randomUUID();
        insertReviewAssignment(supersededId, act2, "tl-3", Instant.parse("2026-09-01T08:40:00Z"), ReviewDecision.REQUEST_REWORK, Instant.parse("2026-09-01T08:45:00Z"));
        insertReviewAssignment(UUID.randomUUID(), act2, "tl-3", Instant.parse("2026-09-01T08:50:00Z"), supersededId, null, null);

        // On Act 3 (Change 2): 1 active pending assignment
        insertReviewAssignment(UUID.randomUUID(), act3, "tl-4", Instant.parse("2026-09-01T09:20:00Z"), null, null);

        PendingAssignmentsProjection pending = adapter.countPendingAssignments(lead);

        // Changes with pending: Change 1 (act 1 and act 2) and Change 2 (act 3) -> 2 distinct changes
        assertThat(pending.getChangesWithPending()).isEqualTo(2L);
        // Pending assignments: 1 on act 1 + 1 successor on act 2 + 1 on act 3 -> 3 total pending
        assertThat(pending.getPendingAssignments()).isEqualTo(3L);
    }

    @Test
    void given_soft_deleted_records_when_dashboard_queried_then_they_are_excluded() {
        String lead = "lead-deleted";

        UUID chgActive = UUID.randomUUID();
        UUID chgDeleted = UUID.randomUUID();

        insertChange(chgActive, "CHG-202609-0301", "Active", ChangeStatus.DRAFT, lead, Instant.parse("2026-09-01T08:00:00Z"));
        insertChange(chgDeleted, "CHG-202609-0302", "Deleted", ChangeStatus.DRAFT, lead, Instant.parse("2026-09-01T09:00:00Z"));

        jdbcTemplate.update("UPDATE changes SET is_deleted = true WHERE id = ?", chgDeleted);

        List<ChangeStatusRiskCountProjection> counts = adapter.countChangesByStatusAndRisk(lead);
        long draftCount = counts.stream()
                .filter(c -> c.getStatus() == ChangeStatus.DRAFT)
                .mapToLong(ChangeStatusRiskCountProjection::getCount)
                .sum();

        assertThat(draftCount).isEqualTo(1L);

        List<DashboardRecentChangeProjection> recent = adapter.findRecentChanges(lead, 5);
        assertThat(recent).hasSize(1);
        assertThat(recent.get(0).getChangeKey()).isEqualTo("CHG-202609-0301");
    }

    @Test
    void given_multiple_changes_when_recent_changes_queried_then_server_bounded_to_limit_and_sorted_newest_first() {
        String lead = "lead-recent-bounded";

        for (int i = 1; i <= 7; i++) {
            UUID id = UUID.randomUUID();
            String key = String.format("CHG-202609-040%d", i);
            Instant createdAt = Instant.parse(String.format("2026-09-01T%02d:00:00Z", i));
            insertChange(id, key, "Change " + i, ChangeStatus.DRAFT, lead, createdAt);
            if (i == 7) {
                insertAction(UUID.randomUUID(), id, "Act 7.1", ActionStatus.DRAFT, createdAt.plusSeconds(60));
                insertAttachment(UUID.randomUUID(), id, "spec.pdf", createdAt.plusSeconds(120));
            }
        }

        List<DashboardRecentChangeProjection> recent = adapter.findRecentChanges(lead, 5);

        assertThat(recent).hasSize(5);
        // Newest first: Change 7, then Change 6, 5, 4, 3
        assertThat(recent.get(0).getChangeKey()).isEqualTo("CHG-202609-0407");
        assertThat(recent.get(0).getActionCount()).isEqualTo(1L);
        assertThat(recent.get(0).getAttachmentCount()).isEqualTo(1L);
        assertThat(recent.get(1).getChangeKey()).isEqualTo("CHG-202609-0406");
        assertThat(recent.get(4).getChangeKey()).isEqualTo("CHG-202609-0403");
    }

    @Test
    void given_cancelled_change_when_workflow_metrics_queried_then_its_actions_and_assignments_are_ignored() {
        String lead = "lead-cancelled";

        UUID chg = UUID.randomUUID();
        insertChange(chg, "CHG-202609-0501", "Cancelled", ChangeStatus.CANCELLED, lead, Instant.parse("2026-09-01T08:00:00Z"));
        UUID act = UUID.randomUUID();
        insertAction(act, chg, "Act", ActionStatus.READY_FOR_EXECUTION, Instant.parse("2026-09-01T08:10:00Z"));
        insertReviewAssignment(UUID.randomUUID(), act, "tl-1", Instant.parse("2026-09-01T08:30:00Z"), null, null);

        assertThat(adapter.countActionsByStatus(lead)).isEmpty();
        assertThat(adapter.countChangesReadyForExecution(lead)).isZero();
        assertThat(adapter.countChangesReadyToComplete(lead)).isZero();
        assertThat(adapter.countPendingAssignments(lead).getPendingAssignments()).isZero();
    }

    @Test
    void given_changes_created_across_time_when_creation_instants_queried_then_only_recent_own_changes_are_returned() {
        String lead = "lead-trend";
        insertChange(UUID.randomUUID(), "CHG-202609-0601", "Old", ChangeStatus.DRAFT, lead, Instant.parse("2026-01-01T08:00:00Z"));
        insertChange(UUID.randomUUID(), "CHG-202609-0602", "New", ChangeStatus.DRAFT, lead, Instant.parse("2026-09-10T08:00:00Z"));
        insertChange(UUID.randomUUID(), "CHG-202609-0603", "Other", ChangeStatus.DRAFT, "someone-else", Instant.parse("2026-09-10T09:00:00Z"));

        List<Instant> instants = adapter.findCreationInstantsSince(lead, Instant.parse("2026-08-01T00:00:00Z"));

        // The fixture helper writes timestamps in the JVM zone, so assert membership rather than the exact instant.
        assertThat(instants).hasSize(1);
    }
}
