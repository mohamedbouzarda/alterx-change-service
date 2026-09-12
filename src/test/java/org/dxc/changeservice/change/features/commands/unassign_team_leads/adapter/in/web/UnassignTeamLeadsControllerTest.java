package org.dxc.changeservice.change.features.commands.unassign_team_leads.adapter.in.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.dxc.changeservice.change.features.commands.unassign_team_leads.application.UnassignTeamLeadsCommand;
import org.dxc.changeservice.change.features.commands.unassign_team_leads.application.port.in.IUnassignTeamLeadsHandler;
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

@DisplayName("UnassignTeamLeadsController web adapter")
@WebMvcTest(UnassignTeamLeadsController.class)
class UnassignTeamLeadsControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private IUnassignTeamLeadsHandler handler;

    @Test
    void given_authenticated_change_lead_and_request_when_team_leads_unassigned_then_command_forwarded() throws Exception {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        List<String> teamLeadIds = List.of("team-lead-1", "team-lead-2");

        mockMvc.perform(delete("/api/v1/changes/{changeId}/actions/{actionId}/team-lead-unassignment/bulk", changeId, actionId)
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(new UnassignTeamLeadsRequest(teamLeadIds))))
                .andExpect(status().isNoContent());

        ArgumentCaptor<UnassignTeamLeadsCommand> captor = ArgumentCaptor.forClass(UnassignTeamLeadsCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().actionId()).isEqualTo(actionId);
        assertThat(captor.getValue().changeLeadId()).isEqualTo("change-lead-1");
        assertThat(captor.getValue().teamLeadIds()).containsExactly("team-lead-1", "team-lead-2");
    }

    @Test
    void given_empty_team_leads_list_when_unassigned_then_bad_request() throws Exception {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/changes/{changeId}/actions/{actionId}/team-lead-unassignment/bulk", changeId, actionId)
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(new UnassignTeamLeadsRequest(List.of()))))
                .andExpect(status().isBadRequest());
    }
}
