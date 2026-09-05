package org.dxc.changeservice.change.features.commands.add_attachments.adapter.in.web;

import org.dxc.changeservice.change.features.commands.add_attachments.application.AddAttachmentsCommand;
import org.dxc.changeservice.change.features.commands.add_attachments.application.port.in.IAddAttachmentsHandler;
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
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("AddAttachmentsController web adapter")
@WebMvcTest(AddAttachmentsController.class)
class AddAttachmentsControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IAddAttachmentsHandler handler;

    @Test
    void given_authenticated_change_lead_and_files_when_attachments_are_added_then_created_response_contains_attachment_ids() throws Exception {
        UUID changeId = UUID.randomUUID();
        UUID firstAttachmentId = UUID.randomUUID();
        UUID secondAttachmentId = UUID.randomUUID();
        when(handler.handle(any(AddAttachmentsCommand.class))).thenReturn(List.of(firstAttachmentId, secondAttachmentId));

        mockMvc.perform(multipart("/api/v1/changes/{changeId}/attachments/bulk", changeId)
                        .file(new MockMultipartFile("files", "rollback.pdf", "application/pdf", "a".getBytes(StandardCharsets.UTF_8)))
                        .file(new MockMultipartFile("files", "diagram.PNG", "image/png", "b".getBytes(StandardCharsets.UTF_8)))
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.attachmentIds[0]").value(firstAttachmentId.toString()))
                .andExpect(jsonPath("$.attachmentIds[1]").value(secondAttachmentId.toString()));

        ArgumentCaptor<AddAttachmentsCommand> captor = ArgumentCaptor.forClass(AddAttachmentsCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().changeLeadId()).isEqualTo("change-lead-1");
        assertThat(captor.getValue().attachments()).extracting(AddAttachmentsCommand.AttachmentItem::extension)
                .containsExactly("pdf", "png");
        assertThat(captor.getValue().attachments().getFirst().fileContent()).containsExactly("a".getBytes(StandardCharsets.UTF_8));
    }
}
