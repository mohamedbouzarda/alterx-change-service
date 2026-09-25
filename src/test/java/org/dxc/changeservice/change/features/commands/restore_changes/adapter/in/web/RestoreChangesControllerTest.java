package org.dxc.changeservice.change.features.commands.restore_changes.adapter.in.web;

import org.dxc.changeservice.change.features.commands.restore_changes.application.RestoreChangesCommand;
import org.dxc.changeservice.change.features.commands.restore_changes.application.port.in.IRestoreChangesHandler;
import org.dxc.changeservice.testsupport.WebAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("RestoreChangesController web adapter")
@WebMvcTest(RestoreChangesController.class)
class RestoreChangesControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IRestoreChangesHandler handler;

    @Test
    void given_authenticated_change_lead_when_changes_are_restored_then_command_is_forwarded_and_ids_are_returned() throws Exception {
        UUID firstChangeId = UUID.randomUUID();
        UUID secondChangeId = UUID.randomUUID();
        when(handler.handle(new RestoreChangesCommand(
                List.of(firstChangeId, secondChangeId), "change-lead-1")))
                .thenReturn(List.of(firstChangeId, secondChangeId));

        mockMvc.perform(post("/api/v1/changes/restore/bulk")
                        .contentType(APPLICATION_JSON)
                        .content("{\"changeIds\":[\"%s\",\"%s\"]}".formatted(firstChangeId, secondChangeId))
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.changeIds[0]").value(firstChangeId.toString()))
                .andExpect(jsonPath("$.changeIds[1]").value(secondChangeId.toString()));

        ArgumentCaptor<RestoreChangesCommand> captor = ArgumentCaptor.forClass(RestoreChangesCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeIds()).containsExactly(firstChangeId, secondChangeId);
        assertThat(captor.getValue().restoredByChangeLeadId()).isEqualTo("change-lead-1");
    }

    @Test
    void given_empty_change_ids_when_changes_are_restored_then_bad_request_is_returned() throws Exception {
        mockMvc.perform(post("/api/v1/changes/restore/bulk")
                        .contentType(APPLICATION_JSON)
                        .content("{\"changeIds\":[]}")
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD")))
                .andExpect(status().isBadRequest());
    }
}
