package org.dxc.changeservice.change.features.commands.send_to_team_review.adapter.in.web;

import org.dxc.changeservice.change.features.commands.send_to_team_review.application.SendToTeamReviewCommand;
import org.dxc.changeservice.change.features.commands.send_to_team_review.application.port.in.ISendToTeamReviewHandler;
import org.dxc.changeservice.testsupport.WebAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("SendToTeamReviewController web adapter")
@WebMvcTest(SendToTeamReviewController.class)
class SendToTeamReviewControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ISendToTeamReviewHandler handler;

    @Test
    void given_authenticated_change_lead_when_change_is_sent_to_team_review_then_command_is_forwarded() throws Exception {
        UUID changeId = UUID.randomUUID();

        mockMvc.perform(post("/api/v1/changes/{changeId}/send-to-team-review", changeId)
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD")))
                .andExpect(status().isNoContent());

        ArgumentCaptor<SendToTeamReviewCommand> captor = ArgumentCaptor.forClass(SendToTeamReviewCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().changeLeadId()).isEqualTo("change-lead-1");
    }
}
