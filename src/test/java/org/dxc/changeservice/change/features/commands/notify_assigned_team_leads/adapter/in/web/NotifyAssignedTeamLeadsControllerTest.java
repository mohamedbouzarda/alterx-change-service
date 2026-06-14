package org.dxc.changeservice.change.features.commands.notify_assigned_team_leads.adapter.in.web;

import org.dxc.changeservice.change.features.commands.notify_assigned_team_leads.application.NotifyAssignedTeamLeadsCommand;
import org.dxc.changeservice.change.features.commands.notify_assigned_team_leads.application.port.in.INotifyAssignedTeamLeadsHandler;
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

@DisplayName("NotifyAssignedTeamLeadsController web adapter")
@WebMvcTest(NotifyAssignedTeamLeadsController.class)
class NotifyAssignedTeamLeadsControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private INotifyAssignedTeamLeadsHandler handler;

    @Test
    void given_authenticated_change_lead_when_team_leads_are_notified_then_command_is_forwarded() throws Exception {
        UUID changeId = UUID.randomUUID();

        mockMvc.perform(post("/api/v1/changes/{changeId}/notifyAssignedTeamLeads", changeId)
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD")))
                .andExpect(status().isNoContent());

        ArgumentCaptor<NotifyAssignedTeamLeadsCommand> captor = ArgumentCaptor.forClass(NotifyAssignedTeamLeadsCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().changeLeadId()).isEqualTo("change-lead-1");
    }
}
