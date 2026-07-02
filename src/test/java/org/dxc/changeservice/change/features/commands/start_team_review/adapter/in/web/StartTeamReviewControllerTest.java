package org.dxc.changeservice.change.features.commands.start_team_review.adapter.in.web;

import org.dxc.changeservice.change.features.commands.start_team_review.application.StartTeamReviewCommand;
import org.dxc.changeservice.change.features.commands.start_team_review.application.port.in.IStartTeamReviewHandler;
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

@DisplayName("StartTeamReviewController web adapter")
@WebMvcTest(StartTeamReviewController.class)
class StartTeamReviewControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IStartTeamReviewHandler handler;

    @Test
    void given_authenticated_change_lead_when_change_is_sent_to_team_review_then_command_is_forwarded() throws Exception {
        UUID changeId = UUID.randomUUID();

        mockMvc.perform(post("/api/v1/changes/{changeId}/start-team-review", changeId)
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD")))
                .andExpect(status().isNoContent());

        ArgumentCaptor<StartTeamReviewCommand> captor = ArgumentCaptor.forClass(StartTeamReviewCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().changeLeadId()).isEqualTo("change-lead-1");
    }
}
