package org.dxc.changeservice.change.features.queries.get_change_workflow_readiness.adapter.in.web;

import org.dxc.changeservice.change.adapter.in.web.security.ChangeReadAccessAuthorizer;
import org.dxc.changeservice.change.features.queries.get_change_workflow_readiness.application.GetChangeWorkflowReadinessQuery;
import org.dxc.changeservice.change.features.queries.get_change_workflow_readiness.application.dtos.ChangeWorkflowReadinessResponse;
import org.dxc.changeservice.change.features.queries.get_change_workflow_readiness.application.port.in.IGetChangeWorkflowReadinessHandler;
import org.dxc.changeservice.testsupport.WebAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("GetChangeWorkflowReadinessController web adapter")
@WebMvcTest(GetChangeWorkflowReadinessController.class)
class GetChangeWorkflowReadinessControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IGetChangeWorkflowReadinessHandler handler;

    @MockitoBean
    private ChangeReadAccessAuthorizer accessAuthorizer;

    @Test
    void given_authorized_user_when_readiness_is_requested_then_authorizes_and_returns_projection() throws Exception {
        UUID changeId = UUID.randomUUID();
        ChangeWorkflowReadinessResponse responseDto = new ChangeWorkflowReadinessResponse(
                "TEAM_REVIEW", 3, 2, 1, 0, false, true, false
        );
        when(handler.handle(new GetChangeWorkflowReadinessQuery(changeId))).thenReturn(responseDto);

        mockMvc.perform(get("/api/v1/changes/{changeId}/workflow-readiness", changeId)
                        .with(jwtWithRole("lead-1", "CHANGE_LEAD")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.changeStatus").value("TEAM_REVIEW"))
                .andExpect(jsonPath("$.actionCount").value(3))
                .andExpect(jsonPath("$.readyForExecutionActionCount").value(2))
                .andExpect(jsonPath("$.pendingTeamLeadAssignmentCount").value(1))
                .andExpect(jsonPath("$.doneActionCount").value(0))
                .andExpect(jsonPath("$.allActionsReadyForExecution").value(false))
                .andExpect(jsonPath("$.hasPendingTeamLeadAssignments").value(true))
                .andExpect(jsonPath("$.allActionsDone").value(false));

        verify(accessAuthorizer).authorizeChangeId(any(), any(), eq(changeId));
        ArgumentCaptor<GetChangeWorkflowReadinessQuery> captor = ArgumentCaptor.forClass(GetChangeWorkflowReadinessQuery.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
    }

    @Test
    void given_unauthenticated_request_when_readiness_is_requested_then_unauthorized_is_returned() throws Exception {
        UUID changeId = UUID.randomUUID();

        mockMvc.perform(get("/api/v1/changes/{changeId}/workflow-readiness", changeId))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void given_unauthorized_role_when_readiness_is_requested_then_forbidden_is_returned() throws Exception {
        UUID changeId = UUID.randomUUID();

        mockMvc.perform(get("/api/v1/changes/{changeId}/workflow-readiness", changeId)
                        .with(jwtWithRole("random-user", "SUPPLIER_APPROVER")))
                .andExpect(status().isForbidden());
    }
}
