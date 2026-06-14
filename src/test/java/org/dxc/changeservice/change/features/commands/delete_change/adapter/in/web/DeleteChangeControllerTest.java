package org.dxc.changeservice.change.features.commands.delete_change.adapter.in.web;

import org.dxc.changeservice.change.features.commands.delete_change.application.DeleteChangeCommand;
import org.dxc.changeservice.change.features.commands.delete_change.application.port.in.IDeleteChangeHandler;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("DeleteChangeController web adapter")
@WebMvcTest(DeleteChangeController.class)
class DeleteChangeControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IDeleteChangeHandler handler;

    @Test
    void given_authenticated_change_lead_when_change_is_deleted_then_command_is_forwarded() throws Exception {
        UUID changeId = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/changes/{changeId}", changeId)
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD")))
                .andExpect(status().isNoContent());

        ArgumentCaptor<DeleteChangeCommand> captor = ArgumentCaptor.forClass(DeleteChangeCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().deletedByChangeLeadId()).isEqualTo("change-lead-1");
    }
}
