package org.dxc.changeservice.change.features.commands.replace_team_lead.adapter.in.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.dxc.changeservice.change.features.commands.replace_team_lead.application.ReplaceTeamLeadCommand;
import org.dxc.changeservice.change.features.commands.replace_team_lead.application.port.in.IReplaceTeamLeadHandler;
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

@DisplayName("ReplaceTeamLeadController web adapter")
@WebMvcTest(ReplaceTeamLeadController.class)
class ReplaceTeamLeadControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private IReplaceTeamLeadHandler handler;

    @Test
    void given_authenticated_change_lead_and_request_when_team_lead_is_replaced_then_command_is_forwarded() throws Exception {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        UUID previousAssignmentId = UUID.randomUUID();

        mockMvc.perform(post("/api/v1/changes/{changeId}/actions/{actionId}/team-lead-replacement", changeId, actionId)
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(new ReplaceTeamLeadRequest(previousAssignmentId, "replacement-team-lead"))))
                .andExpect(status().isNoContent());

        ArgumentCaptor<ReplaceTeamLeadCommand> captor = ArgumentCaptor.forClass(ReplaceTeamLeadCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().actionId()).isEqualTo(actionId);
        assertThat(captor.getValue().changeLeadId()).isEqualTo("change-lead-1");
        assertThat(captor.getValue().previousAssignmentId()).isEqualTo(previousAssignmentId);
        assertThat(captor.getValue().replacementTeamLeadId()).isEqualTo("replacement-team-lead");
    }

    @Test
    void given_null_previous_assignment_id_when_post_then_bad_request_returned() throws Exception {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();

        mockMvc.perform(post("/api/v1/changes/{changeId}/actions/{actionId}/team-lead-replacement", changeId, actionId)
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(new ReplaceTeamLeadRequest(null, "replacement-team-lead"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void given_blank_replacement_team_lead_id_when_post_then_bad_request_returned() throws Exception {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();

        mockMvc.perform(post("/api/v1/changes/{changeId}/actions/{actionId}/team-lead-replacement", changeId, actionId)
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(new ReplaceTeamLeadRequest(UUID.randomUUID(), "   "))))
                .andExpect(status().isBadRequest());
    }
}
