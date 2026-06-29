package org.dxc.changeservice.change.features.commands.assign_team_lead.adapter.in.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.AssignTeamLeadCommand;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.port.in.IAssignTeamLeadHandler;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("AssignTeamLeadController web adapter")
@WebMvcTest(AssignTeamLeadController.class)
class AssignTeamLeadControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private IAssignTeamLeadHandler handler;

    @Test
    void given_authenticated_change_lead_and_request_when_team_lead_is_assigned_then_command_is_forwarded() throws Exception {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();

        mockMvc.perform(post("/api/v1/changes/{changeId}/actions/{actionId}/team-lead-assignment", changeId, actionId)
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(new AssignTeamLeadRequest("team-lead-1"))))
                .andExpect(status().isNoContent());

        ArgumentCaptor<AssignTeamLeadCommand> captor = ArgumentCaptor.forClass(AssignTeamLeadCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().actionId()).isEqualTo(actionId);
        assertThat(captor.getValue().changeLeadId()).isEqualTo("change-lead-1");
        assertThat(captor.getValue().teamLeadId()).isEqualTo("team-lead-1");
        assertThat(captor.getValue().previousAssignmentId()).isNull();
    }

    @Test
    void given_replacement_request_when_team_lead_is_assigned_then_previous_assignment_is_forwarded() throws Exception {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        UUID previousAssignmentId = UUID.randomUUID();

        mockMvc.perform(post("/api/v1/changes/{changeId}/actions/{actionId}/team-lead-assignment", changeId, actionId)
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(
                                new AssignTeamLeadRequest("replacement-team-lead", previousAssignmentId))))
                .andExpect(status().isNoContent());

        ArgumentCaptor<AssignTeamLeadCommand> captor = ArgumentCaptor.forClass(AssignTeamLeadCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().teamLeadId()).isEqualTo("replacement-team-lead");
        assertThat(captor.getValue().previousAssignmentId()).isEqualTo(previousAssignmentId);
    }
}
