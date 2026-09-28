package org.dxc.changeservice.change.features.queries.get_change_workflow_readiness.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.testsupport.PostgresJpaAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ChangeWorkflowReadinessJpa persistence adapter")
@Import(ChangeWorkflowReadinessJpa.class)
class ChangeWorkflowReadinessJpaTest extends PostgresJpaAdapterTestSupport {

    @Autowired
    private ChangeWorkflowReadinessJpa adapter;

    @Test
    void given_change_with_actions_and_assignments_when_readiness_queried_then_counts_are_accurate() {
        UUID changeId = UUID.randomUUID();
        UUID action1Id = UUID.randomUUID();
        UUID action2Id = UUID.randomUUID();
        UUID action3Id = UUID.randomUUID();

        insertChange(changeId, "CHG-202609-0001", "Database migration", ChangeStatus.TEAM_REVIEW,
                "lead-1", Instant.parse("2026-09-01T08:00:00Z"));

        insertAction(action1Id, changeId, "Action 1", ActionStatus.READY_FOR_EXECUTION,
                Instant.parse("2026-09-01T08:10:00Z"));
        insertAction(action2Id, changeId, "Action 2", ActionStatus.READY_FOR_EXECUTION,
                Instant.parse("2026-09-01T08:20:00Z"));
        insertAction(action3Id, changeId, "Action 3", ActionStatus.IN_REVIEW,
                Instant.parse("2026-09-01T08:30:00Z"));

        // Pending assignment on action 3 (active and pending)
        insertReviewAssignment(UUID.randomUUID(), action3Id, "tl-1",
                Instant.parse("2026-09-01T09:00:00Z"), null, null);

        // Approved assignment on action 1 (active but not pending)
        insertReviewAssignment(UUID.randomUUID(), action1Id, "tl-2",
                Instant.parse("2026-09-01T09:10:00Z"), ReviewDecision.APPROVED,
                Instant.parse("2026-09-01T10:00:00Z"));

        // Replaced assignment on action 2 (historical, not active)
        UUID initialAssignmentId = UUID.randomUUID();
        insertReviewAssignment(initialAssignmentId, action2Id, "tl-3",
                Instant.parse("2026-09-01T09:20:00Z"), ReviewDecision.REQUEST_REWORK,
                Instant.parse("2026-09-01T10:30:00Z"));

        // Successor assignment on action 2 (active and approved)
        insertReviewAssignment(UUID.randomUUID(), action2Id, "tl-3",
                Instant.parse("2026-09-01T11:00:00Z"), initialAssignmentId,
                ReviewDecision.APPROVED, Instant.parse("2026-09-01T12:00:00Z"));

        var result = adapter.findByChangeId(changeId);

        assertThat(result).isPresent().get().satisfies(projection -> {
            assertThat(projection.getChangeStatus()).isEqualTo(ChangeStatus.TEAM_REVIEW);
            assertThat(projection.getActionCount()).isEqualTo(3);
            assertThat(projection.getReadyForExecutionActionCount()).isEqualTo(2);
            assertThat(projection.getPendingTeamLeadAssignmentCount()).isEqualTo(1);
            assertThat(projection.getDoneActionCount()).isZero();
        });
    }

    @Test
    void given_change_with_done_actions_when_readiness_queried_then_done_count_is_accurate() {
        UUID changeId = UUID.randomUUID();
        UUID action1Id = UUID.randomUUID();
        UUID action2Id = UUID.randomUUID();

        insertChange(changeId, "CHG-202609-0002", "Deployment", ChangeStatus.IN_PROGRESS,
                "lead-1", Instant.parse("2026-09-01T08:00:00Z"));

        insertAction(action1Id, changeId, "Action 1", ActionStatus.DONE,
                Instant.parse("2026-09-01T08:10:00Z"));
        insertAction(action2Id, changeId, "Action 2", ActionStatus.DONE,
                Instant.parse("2026-09-01T08:20:00Z"));

        var result = adapter.findByChangeId(changeId);

        assertThat(result).isPresent().get().satisfies(projection -> {
            assertThat(projection.getChangeStatus()).isEqualTo(ChangeStatus.IN_PROGRESS);
            assertThat(projection.getActionCount()).isEqualTo(2);
            assertThat(projection.getReadyForExecutionActionCount()).isZero();
            assertThat(projection.getPendingTeamLeadAssignmentCount()).isZero();
            assertThat(projection.getDoneActionCount()).isEqualTo(2);
        });
    }

    @Test
    void given_non_existent_or_deleted_change_when_readiness_queried_then_returns_empty() {
        UUID nonExistentId = UUID.randomUUID();
        assertThat(adapter.findByChangeId(nonExistentId)).isEmpty();

        UUID changeId = UUID.randomUUID();
        insertChange(changeId, "CHG-202609-0003", "Deleted Change", ChangeStatus.TEAM_REVIEW,
                "lead-1", Instant.parse("2026-09-01T08:00:00Z"));
        jdbcTemplate.update("UPDATE changes SET is_deleted = true WHERE id = ?", changeId);

        assertThat(adapter.findByChangeId(changeId)).isEmpty();
    }
}
