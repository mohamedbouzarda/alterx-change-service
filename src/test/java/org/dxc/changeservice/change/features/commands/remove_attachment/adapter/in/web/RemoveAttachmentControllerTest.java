package org.dxc.changeservice.change.features.commands.remove_attachment.adapter.in.web;

import org.dxc.changeservice.change.features.commands.remove_attachment.application.RemoveAttachmentCommand;
import org.dxc.changeservice.change.features.commands.remove_attachment.application.port.in.IRemoveAttachmentHandler;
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

@DisplayName("RemoveAttachmentController web adapter")
@WebMvcTest(RemoveAttachmentController.class)
class RemoveAttachmentControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IRemoveAttachmentHandler handler;

    @Test
    void given_authenticated_change_lead_when_attachment_is_removed_then_command_is_forwarded() throws Exception {
        UUID changeId = UUID.randomUUID();
        UUID attachmentId = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/changes/{changeId}/attachments/{attachmentId}", changeId, attachmentId)
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD")))
                .andExpect(status().isNoContent());

        ArgumentCaptor<RemoveAttachmentCommand> captor = ArgumentCaptor.forClass(RemoveAttachmentCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().attachmentId()).isEqualTo(attachmentId);
        assertThat(captor.getValue().changeLeadId()).isEqualTo("change-lead-1");
    }
}
