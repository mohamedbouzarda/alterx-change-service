package org.dxc.changeservice.change.features.commands.remove_actions.adapter.in.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.dxc.changeservice.change.features.commands.remove_actions.application.RemoveActionsCommand;
import org.dxc.changeservice.change.features.commands.remove_actions.application.port.in.IRemoveActionsHandler;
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
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("RemoveActionsController web adapter")
@WebMvcTest(RemoveActionsController.class)
class RemoveActionsControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private IRemoveActionsHandler handler;

    @Test
    void given_authenticated_change_lead_when_actions_are_removed_in_bulk_then_command_is_forwarded() throws Exception {
        UUID changeId = UUID.randomUUID();
        UUID actionId1 = UUID.randomUUID();
        UUID actionId2 = UUID.randomUUID();
        List<UUID> actionIds = List.of(actionId1, actionId2);

        mockMvc.perform(delete("/api/v1/changes/{changeId}/actions/bulk", changeId)
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(new RemoveActionsRequest(actionIds))))
                .andExpect(status().isNoContent());

        ArgumentCaptor<RemoveActionsCommand> captor = ArgumentCaptor.forClass(RemoveActionsCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().changeLeadId()).isEqualTo("change-lead-1");
        assertThat(captor.getValue().actionIds()).containsExactly(actionId1, actionId2);
    }

    @Test
    void given_empty_action_ids_list_when_removed_then_bad_request() throws Exception {
        UUID changeId = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/changes/{changeId}/actions/bulk", changeId)
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(new RemoveActionsRequest(List.of()))))
                .andExpect(status().isBadRequest());
    }
}
