package org.dxc.changeservice.change.features.commands.replace_team_leads.adapter.in.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.dxc.changeservice.change.features.commands.replace_team_leads.application.ReplaceTeamLeadsCommand;
import org.dxc.changeservice.change.features.commands.replace_team_leads.application.port.in.IReplaceTeamLeadsHandler;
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

@DisplayName("ReplaceTeamLeadsController web adapter")
@WebMvcTest(ReplaceTeamLeadsController.class)
class ReplaceTeamLeadsControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private IReplaceTeamLeadsHandler handler;

    @Test
    void given_authenticated_change_lead_and_request_when_team_leads_are_replaced_then_command_is_forwarded() throws Exception {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        UUID prev1 = UUID.randomUUID();
        UUID prev2 = UUID.randomUUID();

        ReplaceTeamLeadsRequest request = new ReplaceTeamLeadsRequest(List.of(
                new TeamLeadReplacementItem(prev1, "replacement-1"),
                new TeamLeadReplacementItem(prev2, "replacement-2")
        ));

        mockMvc.perform(post("/api/v1/changes/{changeId}/actions/{actionId}/team-lead-replacement/bulk", changeId, actionId)
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(request)))
                .andExpect(status().isNoContent());

        ArgumentCaptor<ReplaceTeamLeadsCommand> captor = ArgumentCaptor.forClass(ReplaceTeamLeadsCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().actionId()).isEqualTo(actionId);
        assertThat(captor.getValue().changeLeadId()).isEqualTo("change-lead-1");
        assertThat(captor.getValue().replacements()).hasSize(2);
        assertThat(captor.getValue().replacements().get(0).previousAssignmentId()).isEqualTo(prev1);
        assertThat(captor.getValue().replacements().get(0).replacementTeamLeadId()).isEqualTo("replacement-1");
        assertThat(captor.getValue().replacements().get(1).previousAssignmentId()).isEqualTo(prev2);
        assertThat(captor.getValue().replacements().get(1).replacementTeamLeadId()).isEqualTo("replacement-2");
    }

    @Test
    void given_empty_replacements_list_when_post_then_bad_request_returned() throws Exception {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();

        mockMvc.perform(post("/api/v1/changes/{changeId}/actions/{actionId}/team-lead-replacement/bulk", changeId, actionId)
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(new ReplaceTeamLeadsRequest(List.of()))))
                .andExpect(status().isBadRequest());
    }
}
