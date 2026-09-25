package org.dxc.changeservice.change.features.commands.restore_change.adapter.in.web;

import org.dxc.changeservice.change.features.commands.restore_change.application.RestoreChangeCommand;
import org.dxc.changeservice.change.features.commands.restore_change.application.port.in.IRestoreChangeHandler;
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
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("RestoreChangeController web adapter")
@WebMvcTest(RestoreChangeController.class)
class RestoreChangeControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IRestoreChangeHandler handler;

    @Test
    void given_authenticated_change_lead_when_change_is_restored_then_command_is_forwarded_and_id_is_returned() throws Exception {
        UUID changeId = UUID.randomUUID();
        when(handler.handle(new RestoreChangeCommand(changeId, "change-lead-1"))).thenReturn(changeId);

        mockMvc.perform(post("/api/v1/changes/restore")
                        .contentType(APPLICATION_JSON)
                        .content("{\"changeId\":\"%s\"}".formatted(changeId))
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.changeId").value(changeId.toString()));

        ArgumentCaptor<RestoreChangeCommand> captor = ArgumentCaptor.forClass(RestoreChangeCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().restoredByChangeLeadId()).isEqualTo("change-lead-1");
    }
}
