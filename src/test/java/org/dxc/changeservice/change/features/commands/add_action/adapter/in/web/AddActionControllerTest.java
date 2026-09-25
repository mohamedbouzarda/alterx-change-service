package org.dxc.changeservice.change.features.commands.add_action.adapter.in.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.dxc.changeservice.change.features.commands.add_action.application.AddActionCommand;
import org.dxc.changeservice.change.features.commands.add_action.application.AddActionResult;
import org.dxc.changeservice.change.features.commands.add_action.application.port.in.IAddActionHandler;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("AddActionController web adapter")
@WebMvcTest(AddActionController.class)
class AddActionControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private IAddActionHandler handler;

    @Test
    void given_authenticated_change_lead_and_request_when_action_is_added_then_created_response_contains_action_id() throws Exception {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        String actionKey = "CHG-202605-0001-ACT-01";
        when(handler.handle(any(AddActionCommand.class))).thenReturn(new AddActionResult(actionId, actionKey));

        mockMvc.perform(post("/api/v1/changes/{changeId}/actions", changeId)
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(new AddActionRequest(
                                "Deploy API",
                                "Deploy new API version.",
                                "Rollback to previous deployment."))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.actionId").value(actionId.toString()))
                .andExpect(jsonPath("$.actionKey").value(actionKey));

        ArgumentCaptor<AddActionCommand> captor = ArgumentCaptor.forClass(AddActionCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().changeLeadId()).isEqualTo("change-lead-1");
        assertThat(captor.getValue().title()).isEqualTo("Deploy API");
        assertThat(captor.getValue().description()).isEqualTo("Deploy new API version.");
        assertThat(captor.getValue().rollbackPlan()).isEqualTo("Rollback to previous deployment.");
    }
}
