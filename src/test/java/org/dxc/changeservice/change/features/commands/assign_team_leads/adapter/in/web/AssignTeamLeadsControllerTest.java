package org.dxc.changeservice.change.features.commands.assign_team_leads.adapter.in.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.dxc.changeservice.change.features.commands.assign_team_leads.application.AssignTeamLeadsCommand;
import org.dxc.changeservice.change.features.commands.assign_team_leads.application.port.in.IAssignTeamLeadsHandler;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("AssignTeamLeadsController web adapter")
@WebMvcTest(AssignTeamLeadsController.class)
class AssignTeamLeadsControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private IAssignTeamLeadsHandler handler;

    @Test
    void given_authenticated_change_lead_and_request_when_team_leads_are_assigned_in_bulk_then_command_is_forwarded() throws Exception {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        List<String> teamLeadIds = List.of("team-lead-1", "team-lead-2");

        mockMvc.perform(post("/api/v1/changes/{changeId}/actions/{actionId}/team-lead-assignments/bulk", changeId, actionId)
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(new AssignTeamLeadsRequest(teamLeadIds))))
                .andExpect(status().isNoContent());

        ArgumentCaptor<AssignTeamLeadsCommand> captor = ArgumentCaptor.forClass(AssignTeamLeadsCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().actionId()).isEqualTo(actionId);
        assertThat(captor.getValue().changeLeadId()).isEqualTo("change-lead-1");
        assertThat(captor.getValue().teamLeadIds()).containsExactly("team-lead-1", "team-lead-2");
    }

    @Test
    void given_empty_team_leads_list_when_assigned_then_bad_request() throws Exception {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();

        mockMvc.perform(post("/api/v1/changes/{changeId}/actions/{actionId}/team-lead-assignments/bulk", changeId, actionId)
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(new AssignTeamLeadsRequest(List.of()))))
                .andExpect(status().isBadRequest());
    }
}
