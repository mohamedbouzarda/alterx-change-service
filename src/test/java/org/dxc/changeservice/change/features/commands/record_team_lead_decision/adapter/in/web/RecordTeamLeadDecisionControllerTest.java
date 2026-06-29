package org.dxc.changeservice.change.features.commands.record_team_lead_decision.adapter.in.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.features.commands.record_team_lead_decision.application.RecordTeamLeadDecisionCommand;
import org.dxc.changeservice.change.features.commands.record_team_lead_decision.application.port.in.IRecordTeamLeadDecisionHandler;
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
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("RecordTeamLeadDecisionController web adapter")
@WebMvcTest(RecordTeamLeadDecisionController.class)
class RecordTeamLeadDecisionControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private IRecordTeamLeadDecisionHandler handler;

    @Test
    void given_authenticated_team_lead_and_request_when_decision_is_recorded_then_command_is_forwarded() throws Exception {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();

        mockMvc.perform(post("/api/v1/changes/{changeId}/actions/{actionId}/team-lead-decision", changeId, actionId)
                        .with(jwtWithRole("team-lead-1", "TEAM_LEAD"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(new RecordTeamLeadDecisionRequest(
                                ReviewDecision.APPROVED,
                                "Ready for execution"))))
                .andExpect(status().isNoContent());

        ArgumentCaptor<RecordTeamLeadDecisionCommand> captor = ArgumentCaptor.forClass(RecordTeamLeadDecisionCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().actionId()).isEqualTo(actionId);
        assertThat(captor.getValue().teamLeadId()).isEqualTo("team-lead-1");
        assertThat(captor.getValue().decision()).isEqualTo(ReviewDecision.APPROVED);
        assertThat(captor.getValue().justification()).isEqualTo("Ready for execution");
    }

    @Test
    void given_blank_justification_when_decision_is_recorded_then_request_is_rejected() throws Exception {
        mockMvc.perform(post("/api/v1/changes/{changeId}/actions/{actionId}/team-lead-decision",
                        UUID.randomUUID(), UUID.randomUUID())
                        .with(jwtWithRole("team-lead-1", "TEAM_LEAD"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(new RecordTeamLeadDecisionRequest(
                                ReviewDecision.APPROVED, " "))))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(handler);
    }
}
