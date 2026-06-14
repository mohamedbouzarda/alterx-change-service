package org.dxc.changeservice.change.features.commands.mark_action_as_done.adapter.in.web;

import org.dxc.changeservice.change.features.commands.mark_action_as_done.application.MarkActionAsDoneCommand;
import org.dxc.changeservice.change.features.commands.mark_action_as_done.application.port.in.IMarkActionAsDoneHandler;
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

@DisplayName("MarkActionAsDoneController web adapter")
@WebMvcTest(MarkActionAsDoneController.class)
class MarkActionAsDoneControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IMarkActionAsDoneHandler handler;

    @Test
    void given_authenticated_team_lead_when_action_is_marked_done_then_command_is_forwarded() throws Exception {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();

        mockMvc.perform(post("/api/v1/changes/{changeId}/actions/{actionId}/done", changeId, actionId)
                        .with(jwtWithRole("team-lead-1", "TEAM_LEAD")))
                .andExpect(status().isNoContent());

        ArgumentCaptor<MarkActionAsDoneCommand> captor = ArgumentCaptor.forClass(MarkActionAsDoneCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().actionId()).isEqualTo(actionId);
        assertThat(captor.getValue().teamLeadId()).isEqualTo("team-lead-1");
    }
}
