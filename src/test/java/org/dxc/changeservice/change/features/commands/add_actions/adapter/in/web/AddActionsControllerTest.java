package org.dxc.changeservice.change.features.commands.add_actions.adapter.in.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.dxc.changeservice.change.features.commands.add_actions.application.AddActionsCommand;
import org.dxc.changeservice.change.features.commands.add_actions.application.AddActionsResult;
import org.dxc.changeservice.change.features.commands.add_actions.application.port.in.IAddActionsHandler;
import org.dxc.changeservice.testsupport.WebAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("AddActionsController web adapter")
@WebMvcTest(AddActionsController.class)
class AddActionsControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private IAddActionsHandler handler;

    @Test
    void given_authenticated_change_lead_and_request_when_actions_are_added_then_created_response_contains_action_ids() throws Exception {
        UUID changeId = UUID.randomUUID();
        UUID firstActionId = UUID.randomUUID();
        UUID secondActionId = UUID.randomUUID();
        when(handler.handle(any(AddActionsCommand.class))).thenReturn(new AddActionsResult(
                List.of(firstActionId, secondActionId),
                List.of("CHG-202605-0001-ACT-01", "CHG-202605-0001-ACT-02")
        ));

        mockMvc.perform(post("/api/v1/changes/{changeId}/actions/bulk", changeId)
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(new AddActionsRequest(List.of(
                                new AddActionsRequest.ActionRequest("Deploy API", "Deploy v2", "Rollback v1"),
                                new AddActionsRequest.ActionRequest("Smoke test", "Verify health", "Escalate")
                        )))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.actionIds[0]").value(firstActionId.toString()))
                .andExpect(jsonPath("$.actionIds[1]").value(secondActionId.toString()))
                .andExpect(jsonPath("$.actionKeys[0]").value("CHG-202605-0001-ACT-01"))
                .andExpect(jsonPath("$.actionKeys[1]").value("CHG-202605-0001-ACT-02"));

        ArgumentCaptor<AddActionsCommand> captor = ArgumentCaptor.forClass(AddActionsCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().changeLeadId()).isEqualTo("change-lead-1");
        assertThat(captor.getValue().actionCommands()).hasSize(2);
        assertThat(captor.getValue().actionCommands().getFirst().title()).isEqualTo("Deploy API");
        assertThat(captor.getValue().actionCommands().getLast().rollbackPlan()).isEqualTo("Escalate");
    }

    @Test
    void given_invalid_nested_action_when_actions_are_added_then_validation_error_is_returned() throws Exception {
        UUID changeId = UUID.randomUUID();

        mockMvc.perform(post("/api/v1/changes/{changeId}/actions/bulk", changeId)
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(new AddActionsRequest(List.of(
                                new AddActionsRequest.ActionRequest("", "Deploy v2", "Rollback v1")
                        )))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("REQUEST_VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors[?(@.field == 'actions[0].title')]").exists());

        verify(handler, never()).handle(any(AddActionsCommand.class));
    }
}
