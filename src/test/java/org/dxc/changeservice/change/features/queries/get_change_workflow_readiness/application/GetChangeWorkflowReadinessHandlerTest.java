package org.dxc.changeservice.change.features.queries.get_change_workflow_readiness.application;

import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.features.queries.get_change_workflow_readiness.application.dtos.ChangeWorkflowReadinessResponse;
import org.dxc.changeservice.change.features.queries.get_change_workflow_readiness.application.port.out.IChangeWorkflowReadinessQuery;
import org.dxc.changeservice.change.features.queries.get_change_workflow_readiness.application.projections.ChangeWorkflowReadinessProjection;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@DisplayName("GetChangeWorkflowReadinessHandler application feature")
@ExtendWith(MockitoExtension.class)
class GetChangeWorkflowReadinessHandlerTest {

    @Mock
    private IChangeWorkflowReadinessQuery workflowReadinessQuery;

    @InjectMocks
    private GetChangeWorkflowReadinessHandler handler;

    @Test
    void given_existing_change_with_mixed_actions_when_readiness_is_requested_then_correct_projection_is_returned() {
        UUID changeId = UUID.randomUUID();
        when(workflowReadinessQuery.findByChangeId(changeId))
                .thenReturn(Optional.of(new TestWorkflowReadinessProjection(
                        ChangeStatus.TEAM_REVIEW, 3, 2, 1, 0
                )));

        ChangeWorkflowReadinessResponse response = handler.handle(new GetChangeWorkflowReadinessQuery(changeId));

        assertThat(response.changeStatus()).isEqualTo("TEAM_REVIEW");
        assertThat(response.actionCount()).isEqualTo(3);
        assertThat(response.readyForExecutionActionCount()).isEqualTo(2);
        assertThat(response.pendingTeamLeadAssignmentCount()).isEqualTo(1);
        assertThat(response.doneActionCount()).isEqualTo(0);
        assertThat(response.allActionsReadyForExecution()).isFalse();
        assertThat(response.hasPendingTeamLeadAssignments()).isTrue();
        assertThat(response.allActionsDone()).isFalse();
    }

    @Test
    void given_change_with_all_actions_ready_for_execution_when_readiness_is_requested_then_all_actions_ready_is_true() {
        UUID changeId = UUID.randomUUID();
        when(workflowReadinessQuery.findByChangeId(changeId))
                .thenReturn(Optional.of(new TestWorkflowReadinessProjection(
                        ChangeStatus.TEAM_REVIEW, 2, 2, 0, 0
                )));

        ChangeWorkflowReadinessResponse response = handler.handle(new GetChangeWorkflowReadinessQuery(changeId));

        assertThat(response.changeStatus()).isEqualTo("TEAM_REVIEW");
        assertThat(response.actionCount()).isEqualTo(2);
        assertThat(response.readyForExecutionActionCount()).isEqualTo(2);
        assertThat(response.pendingTeamLeadAssignmentCount()).isEqualTo(0);
        assertThat(response.doneActionCount()).isEqualTo(0);
        assertThat(response.allActionsReadyForExecution()).isTrue();
        assertThat(response.hasPendingTeamLeadAssignments()).isFalse();
        assertThat(response.allActionsDone()).isFalse();
    }

    @Test
    void given_change_with_all_actions_done_when_readiness_is_requested_then_all_actions_done_is_true() {
        UUID changeId = UUID.randomUUID();
        when(workflowReadinessQuery.findByChangeId(changeId))
                .thenReturn(Optional.of(new TestWorkflowReadinessProjection(
                        ChangeStatus.IN_PROGRESS, 4, 0, 0, 4
                )));

        ChangeWorkflowReadinessResponse response = handler.handle(new GetChangeWorkflowReadinessQuery(changeId));

        assertThat(response.changeStatus()).isEqualTo("IN_PROGRESS");
        assertThat(response.actionCount()).isEqualTo(4);
        assertThat(response.readyForExecutionActionCount()).isEqualTo(0);
        assertThat(response.pendingTeamLeadAssignmentCount()).isEqualTo(0);
        assertThat(response.doneActionCount()).isEqualTo(4);
        assertThat(response.allActionsReadyForExecution()).isFalse();
        assertThat(response.hasPendingTeamLeadAssignments()).isFalse();
        assertThat(response.allActionsDone()).isTrue();
    }

    @Test
    void given_change_with_zero_actions_when_readiness_is_requested_then_all_boolean_invariants_are_false() {
        UUID changeId = UUID.randomUUID();
        when(workflowReadinessQuery.findByChangeId(changeId))
                .thenReturn(Optional.of(new TestWorkflowReadinessProjection(
                        ChangeStatus.DRAFT, 0, 0, 0, 0
                )));

        ChangeWorkflowReadinessResponse response = handler.handle(new GetChangeWorkflowReadinessQuery(changeId));

        assertThat(response.changeStatus()).isEqualTo("DRAFT");
        assertThat(response.actionCount()).isZero();
        assertThat(response.readyForExecutionActionCount()).isZero();
        assertThat(response.pendingTeamLeadAssignmentCount()).isZero();
        assertThat(response.doneActionCount()).isZero();
        assertThat(response.allActionsReadyForExecution()).isFalse();
        assertThat(response.hasPendingTeamLeadAssignments()).isFalse();
        assertThat(response.allActionsDone()).isFalse();
    }

    @Test
    void given_missing_change_when_readiness_is_requested_then_resource_not_found_is_thrown() {
        UUID changeId = UUID.randomUUID();
        when(workflowReadinessQuery.findByChangeId(changeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new GetChangeWorkflowReadinessQuery(changeId)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Change with id=[ " + changeId + " ] was not found.");
    }

    private record TestWorkflowReadinessProjection(
            ChangeStatus changeStatus,
            long actionCount,
            long readyForExecutionActionCount,
            long pendingTeamLeadAssignmentCount,
            long doneActionCount
    ) implements ChangeWorkflowReadinessProjection {
        @Override public ChangeStatus getChangeStatus() { return changeStatus; }
        @Override public long getActionCount() { return actionCount; }
        @Override public long getReadyForExecutionActionCount() { return readyForExecutionActionCount; }
        @Override public long getPendingTeamLeadAssignmentCount() { return pendingTeamLeadAssignmentCount; }
        @Override public long getDoneActionCount() { return doneActionCount; }
    }
}
