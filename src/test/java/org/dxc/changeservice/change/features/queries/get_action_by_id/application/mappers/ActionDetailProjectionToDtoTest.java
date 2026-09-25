package org.dxc.changeservice.change.features.queries.get_action_by_id.application.mappers;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.features.queries.get_action_by_id.application.dtos.ActionDetailResponse;
import org.dxc.changeservice.change.features.queries.get_action_by_id.application.projections.ActionDetailProjection;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Action detail projection mapper")
class ActionDetailProjectionToDtoTest {

    @Test
    void given_action_detail_projection_when_mapped_then_action_fields_and_counts_are_copied() {
        UUID actionId = UUID.randomUUID();
        String actionKey = "CHG-202605-0001-ACT-01";
        ActionDetailProjection projection = new TestActionDetailProjection(
                actionId, actionKey, "Action title", "Action description", "Rollback plan", ActionStatus.IN_REVIEW,
                Instant.parse("2026-05-25T08:00:00Z"), 3, 1, 1, 1, 0);

        ActionDetailResponse response = ActionDetailProjectionToDto.toDetailResponse(projection);

        assertThat(response.id()).isEqualTo(actionId);
        assertThat(response.key()).isEqualTo(actionKey);
        assertThat(response.description()).isEqualTo("Action description");
        assertThat(response.rollbackPlan()).isEqualTo("Rollback plan");
        assertThat(response.status()).isEqualTo("IN_REVIEW");
        assertThat(response.assignmentCount()).isEqualTo(3);
        assertThat(response.pendingAssignmentCount()).isEqualTo(1);
    }

    private record TestActionDetailProjection(
            UUID id, String key, String title, String description, String rollbackPlan, ActionStatus status,
            Instant createdAt, long assignmentCount, long pendingAssignmentCount,
            long approvedCount, long reworkRequestedCount, long replacementRequiredCount
    ) implements ActionDetailProjection {
        @Override public UUID getId() { return id; }
        @Override public String getKey() { return key; }
        @Override public String getTitle() { return title; }
        @Override public String getDescription() { return description; }
        @Override public String getRollbackPlan() { return rollbackPlan; }
        @Override public ActionStatus getStatus() { return status; }
        @Override public Instant getCreatedAt() { return createdAt; }
        @Override public long getAssignmentCount() { return assignmentCount; }
        @Override public long getPendingAssignmentCount() { return pendingAssignmentCount; }
        @Override public long getApprovedCount() { return approvedCount; }
        @Override public long getReworkRequestedCount() { return reworkRequestedCount; }
        @Override public long getReplacementRequiredCount() { return replacementRequiredCount; }
    }
}
