package org.dxc.changeservice.change.features.commands.add_attachment.adapter.in.web;

import org.dxc.changeservice.change.features.commands.add_attachment.application.AddAttachmentCommand;
import org.dxc.changeservice.change.features.commands.add_attachment.application.port.in.IAddAttachmentHandler;
import org.dxc.changeservice.testsupport.WebAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("AddAttachmentController web adapter")
@WebMvcTest(AddAttachmentController.class)
class AddAttachmentControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IAddAttachmentHandler handler;

    @Test
    void given_authenticated_change_lead_and_file_when_attachment_is_added_then_created_response_contains_attachment_id() throws Exception {
        UUID changeId = UUID.randomUUID();
        UUID attachmentId = UUID.randomUUID();
        when(handler.handle(any(AddAttachmentCommand.class))).thenReturn(attachmentId);

        mockMvc.perform(multipart("/api/v1/changes/{changeId}/attachments", changeId)
                        .file(new MockMultipartFile(
                                "file",
                                "rollback.PDF",
                                "application/pdf",
                                "content".getBytes(StandardCharsets.UTF_8)))
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.attachmentId").value(attachmentId.toString()));

        ArgumentCaptor<AddAttachmentCommand> captor = ArgumentCaptor.forClass(AddAttachmentCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().changeLeadId()).isEqualTo("change-lead-1");
        assertThat(captor.getValue().name()).isEqualTo("rollback");
        assertThat(captor.getValue().extension()).isEqualTo("pdf");
        assertThat(captor.getValue().fileContent()).containsExactly("content".getBytes(StandardCharsets.UTF_8));
    }
}
