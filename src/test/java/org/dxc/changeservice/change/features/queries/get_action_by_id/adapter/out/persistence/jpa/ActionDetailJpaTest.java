package org.dxc.changeservice.change.features.queries.get_action_by_id.adapter.out.persistence.jpa;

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

@DisplayName("ActionDetailJpa persistence adapter")
@Import(ActionDetailJpa.class)
class ActionDetailJpaTest extends PostgresJpaAdapterTestSupport {

    @Autowired
    private ActionDetailJpa adapter;

    @Test
    void given_active_action_in_active_change_when_detail_is_requested_then_fields_and_counts_are_returned() {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        insertChange(changeId, "CHG-202608-0001", "Parent", ChangeStatus.TEAM_REVIEW,
                "lead-1", Instant.parse("2026-08-01T08:00:00Z"));
        insertAction(actionId, changeId, "Prepare rollout", ActionStatus.IN_REVIEW,
                Instant.parse("2026-08-01T09:00:00Z"));
        insertReviewAssignment(UUID.randomUUID(), actionId, "team-lead-1",
                Instant.parse("2026-08-01T09:10:00Z"), null, null);
        insertReviewAssignment(UUID.randomUUID(), actionId, "team-lead-2",
                Instant.parse("2026-08-01T09:20:00Z"), ReviewDecision.APPROVED,
                Instant.parse("2026-08-01T09:30:00Z"));

        var detail = adapter.findByIdAndChangeId(changeId, actionId);

        assertThat(detail).isPresent().get().satisfies(projection -> {
            assertThat(projection.getTitle()).isEqualTo("Prepare rollout");
            assertThat(projection.getDescription()).isEqualTo("Description for Prepare rollout");
            assertThat(projection.getAssignmentCount()).isEqualTo(2);
            assertThat(projection.getPendingAssignmentCount()).isEqualTo(1);
            assertThat(projection.getApprovedCount()).isEqualTo(1);
        });
    }

    @Test
    void given_action_from_another_or_deleted_change_when_detail_is_requested_then_no_detail_is_returned() {
        UUID changeId = UUID.randomUUID();
        UUID otherChangeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        insertChange(changeId, "CHG-202608-0001", "Parent", ChangeStatus.TEAM_REVIEW,
                "lead-1", Instant.parse("2026-08-01T08:00:00Z"));
        insertChange(otherChangeId, "CHG-202608-0002", "Other", ChangeStatus.TEAM_REVIEW,
                "lead-1", Instant.parse("2026-08-01T08:10:00Z"));
        insertAction(actionId, otherChangeId, "Other action", ActionStatus.IN_REVIEW,
                Instant.parse("2026-08-01T09:00:00Z"));

        assertThat(adapter.findByIdAndChangeId(changeId, actionId)).isEmpty();
        jdbcTemplate.update("UPDATE changes SET is_deleted = true WHERE id = ?", otherChangeId);
        assertThat(adapter.findByIdAndChangeId(otherChangeId, actionId)).isEmpty();
    }
}
