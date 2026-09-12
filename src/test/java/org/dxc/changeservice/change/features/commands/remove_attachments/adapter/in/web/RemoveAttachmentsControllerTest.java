package org.dxc.changeservice.change.features.commands.remove_attachments.adapter.in.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.dxc.changeservice.change.features.commands.remove_attachments.application.RemoveAttachmentsCommand;
import org.dxc.changeservice.change.features.commands.remove_attachments.application.port.in.IRemoveAttachmentsHandler;
import org.dxc.changeservice.testsupport.WebAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("RemoveAttachmentsController web adapter")
@WebMvcTest(RemoveAttachmentsController.class)
class RemoveAttachmentsControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private IRemoveAttachmentsHandler handler;

    @Test
    void given_authenticated_change_lead_when_attachments_are_removed_in_bulk_then_command_is_forwarded() throws Exception {
        UUID changeId = UUID.randomUUID();
        UUID attId1 = UUID.randomUUID();
        UUID attId2 = UUID.randomUUID();
        List<UUID> attachmentIds = List.of(attId1, attId2);

        mockMvc.perform(delete("/api/v1/changes/{changeId}/attachments/bulk", changeId)
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(new RemoveAttachmentsRequest(attachmentIds))))
                .andExpect(status().isNoContent());

        ArgumentCaptor<RemoveAttachmentsCommand> captor = ArgumentCaptor.forClass(RemoveAttachmentsCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().changeLeadId()).isEqualTo("change-lead-1");
        assertThat(captor.getValue().attachmentIds()).containsExactly(attId1, attId2);
    }

    @Test
    void given_empty_attachment_ids_list_when_removed_then_bad_request() throws Exception {
        UUID changeId = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/changes/{changeId}/attachments/bulk", changeId)
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(new RemoveAttachmentsRequest(List.of()))))
                .andExpect(status().isBadRequest());
    }
}
