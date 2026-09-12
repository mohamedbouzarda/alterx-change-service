package org.dxc.changeservice.change.features.commands.unassign_team_lead.adapter.in.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.dxc.changeservice.change.features.commands.unassign_team_lead.application.UnassignTeamLeadCommand;
import org.dxc.changeservice.change.features.commands.unassign_team_lead.application.port.in.IUnassignTeamLeadHandler;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("UnassignTeamLeadController web adapter")
@WebMvcTest(UnassignTeamLeadController.class)
class UnassignTeamLeadControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private IUnassignTeamLeadHandler handler;

    @Test
    void given_authenticated_change_lead_and_request_when_team_lead_unassigned_then_command_forwarded() throws Exception {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        String teamLeadId = "team-lead-1";

        mockMvc.perform(delete("/api/v1/changes/{changeId}/actions/{actionId}/team-lead-unassignment", changeId, actionId)
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(new UnassignTeamLeadRequest(teamLeadId))))
                .andExpect(status().isNoContent());

        ArgumentCaptor<UnassignTeamLeadCommand> captor = ArgumentCaptor.forClass(UnassignTeamLeadCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().actionId()).isEqualTo(actionId);
        assertThat(captor.getValue().changeLeadId()).isEqualTo("change-lead-1");
        assertThat(captor.getValue().teamLeadId()).isEqualTo(teamLeadId);
    }

    @Test
    void given_blank_team_lead_id_when_unassigned_then_bad_request() throws Exception {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/changes/{changeId}/actions/{actionId}/team-lead-unassignment", changeId, actionId)
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(new UnassignTeamLeadRequest("   "))))
                .andExpect(status().isBadRequest());
    }
}
