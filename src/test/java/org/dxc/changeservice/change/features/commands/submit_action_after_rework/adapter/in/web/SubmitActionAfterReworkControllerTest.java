package org.dxc.changeservice.change.features.commands.submit_action_after_rework.adapter.in.web;

import org.dxc.changeservice.change.features.commands.submit_action_after_rework.application.SubmitActionAfterReworkCommand;
import org.dxc.changeservice.change.features.commands.submit_action_after_rework.application.port.in.ISubmitActionAfterReworkHandler;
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

@DisplayName("SubmitActionAfterReworkController web adapter")
@WebMvcTest(SubmitActionAfterReworkController.class)
class SubmitActionAfterReworkControllerTest extends WebAdapterTestSupport {
    @Autowired private MockMvc mockMvc;
    @MockitoBean private ISubmitActionAfterReworkHandler handler;

    @Test
    void given_change_lead_when_action_is_submitted_after_rework_then_command_is_forwarded() throws Exception {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();

        mockMvc.perform(post("/api/v1/changes/{changeId}/actions/{actionId}/submit-after-rework",
                        changeId, actionId)
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD")))
                .andExpect(status().isNoContent());

        ArgumentCaptor<SubmitActionAfterReworkCommand> captor =
                ArgumentCaptor.forClass(SubmitActionAfterReworkCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().actionId()).isEqualTo(actionId);
        assertThat(captor.getValue().changeLeadId()).isEqualTo("change-lead-1");
    }
}
