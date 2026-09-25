package org.dxc.changeservice.change.features.queries.filter_actions.application.mappers;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.features.queries.filter_actions.application.dtos.ActionSummaryResponse;
import org.dxc.changeservice.change.features.queries.filter_actions.application.projections.ActionSummaryProjection;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Action summary projection mapper")
class ActionSummaryProjectionToDtoTest {

    @Test
    void given_action_summary_projection_when_mapped_then_all_fields_are_copied_to_response() {
        UUID actionId = UUID.randomUUID();
        String actionKey = "CHG-202605-0001-ACT-01";
        ActionSummaryProjection projection = new TestActionSummaryProjection(
                actionId, actionKey, "Action title", ActionStatus.IN_REVIEW,
                Instant.parse("2026-05-25T08:00:00Z"), 3, 1, 1, 1, 0);

        ActionSummaryResponse response = ActionSummaryProjectionToDto.toResponse(projection);

        assertThat(response.id()).isEqualTo(actionId);
        assertThat(response.key()).isEqualTo(actionKey);
        assertThat(response.status()).isEqualTo("IN_REVIEW");
        assertThat(response.assignmentCount()).isEqualTo(3);
        assertThat(response.pendingAssignmentCount()).isEqualTo(1);
    }

    private record TestActionSummaryProjection(
            UUID id, String key, String title, ActionStatus status, Instant createdAt,
            long assignmentCount, long pendingAssignmentCount, long approvedCount,
            long reworkRequestedCount, long replacementRequiredCount
    ) implements ActionSummaryProjection {
        @Override public UUID getId() { return id; }
        @Override public String getKey() { return key; }
        @Override public String getTitle() { return title; }
        @Override public ActionStatus getStatus() { return status; }
        @Override public Instant getCreatedAt() { return createdAt; }
        @Override public long getAssignmentCount() { return assignmentCount; }
        @Override public long getPendingAssignmentCount() { return pendingAssignmentCount; }
        @Override public long getApprovedCount() { return approvedCount; }
        @Override public long getReworkRequestedCount() { return reworkRequestedCount; }
        @Override public long getReplacementRequiredCount() { return replacementRequiredCount; }
    }
}
