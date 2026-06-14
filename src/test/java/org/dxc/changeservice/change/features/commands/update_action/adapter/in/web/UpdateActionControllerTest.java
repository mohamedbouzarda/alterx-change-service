package org.dxc.changeservice.change.features.commands.update_action.adapter.in.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.dxc.changeservice.change.features.commands.update_action.application.UpdateActionCommand;
import org.dxc.changeservice.change.features.commands.update_action.application.port.in.IUpdateActionHandler;
import org.dxc.changeservice.testsupport.WebAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("UpdateActionController web adapter")
@WebMvcTest(UpdateActionController.class)
class UpdateActionControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private IUpdateActionHandler handler;

    @Test
    void given_authenticated_change_lead_and_put_request_when_action_is_replaced_then_command_is_forwarded() throws Exception {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();

        mockMvc.perform(put("/api/v1/changes/{changeId}/actions/{actionId}", changeId, actionId)
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(new UpdateActionRequest(
                                "Deploy API",
                                "Deploy new API version.",
                                "Rollback to previous deployment."))))
                .andExpect(status().isNoContent());

        ArgumentCaptor<UpdateActionCommand> captor = ArgumentCaptor.forClass(UpdateActionCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().actionId()).isEqualTo(actionId);
        assertThat(captor.getValue().changeLeadId()).isEqualTo("change-lead-1");
        assertThat(captor.getValue().title()).isEqualTo("Deploy API");
        assertThat(captor.getValue().rollbackPlan()).isEqualTo("Rollback to previous deployment.");
    }

    @Test
    void given_authenticated_change_lead_and_patch_params_when_action_is_partially_updated_then_command_is_forwarded() throws Exception {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();

        mockMvc.perform(patch("/api/v1/changes/{changeId}/actions/{actionId}", changeId, actionId)
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD"))
                        .param("title", "Deploy API"))
                .andExpect(status().isNoContent());

        ArgumentCaptor<UpdateActionCommand> captor = ArgumentCaptor.forClass(UpdateActionCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().actionId()).isEqualTo(actionId);
        assertThat(captor.getValue().changeLeadId()).isEqualTo("change-lead-1");
        assertThat(captor.getValue().title()).isEqualTo("Deploy API");
        assertThat(captor.getValue().description()).isNull();
        assertThat(captor.getValue().rollbackPlan()).isNull();
    }
}
