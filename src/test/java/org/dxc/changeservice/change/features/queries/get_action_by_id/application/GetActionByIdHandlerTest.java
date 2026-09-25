package org.dxc.changeservice.change.features.queries.get_action_by_id.application;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.features.queries.get_action_by_id.application.dtos.ActionDetailResponse;
import org.dxc.changeservice.change.features.queries.get_action_by_id.application.port.out.IActionDetailQuery;
import org.dxc.changeservice.change.features.queries.get_action_by_id.application.projections.ActionDetailProjection;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@DisplayName("Get action by id feature")
@ExtendWith(MockitoExtension.class)
class GetActionByIdHandlerTest {

    @Mock
    private IActionDetailQuery actionDetailQuery;

    @InjectMocks
    private GetActionByIdHandler handler;

    @Test
    void given_active_action_in_change_when_get_by_id_then_detail_response_is_returned() {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        when(actionDetailQuery.findByIdAndChangeId(changeId, actionId))
                .thenReturn(Optional.of(new TestActionDetailProjection(actionId)));

        ActionDetailResponse response = handler.handle(new GetActionByIdQuery(changeId, actionId));

        assertThat(response.id()).isEqualTo(actionId);
        assertThat(response.description()).isEqualTo("Action description");
        assertThat(response.assignmentCount()).isEqualTo(2);
    }

    @Test
    void given_missing_or_mismatched_action_when_get_by_id_then_resource_not_found_is_thrown() {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        when(actionDetailQuery.findByIdAndChangeId(changeId, actionId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new GetActionByIdQuery(changeId, actionId)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private record TestActionDetailProjection(UUID id) implements ActionDetailProjection {
        @Override public UUID getId() { return id; }
        @Override public String getKey() { return "CHG-202605-0001-ACT-01"; }
        @Override public String getTitle() { return "Action title"; }
        @Override public String getDescription() { return "Action description"; }
        @Override public String getRollbackPlan() { return "Rollback plan"; }
        @Override public ActionStatus getStatus() { return ActionStatus.IN_REVIEW; }
        @Override public Instant getCreatedAt() { return Instant.parse("2026-08-01T08:00:00Z"); }
        @Override public long getAssignmentCount() { return 2; }
        @Override public long getPendingAssignmentCount() { return 1; }
        @Override public long getApprovedCount() { return 1; }
        @Override public long getReworkRequestedCount() { return 0; }
        @Override public long getReplacementRequiredCount() { return 0; }
    }
}
