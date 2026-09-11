package org.dxc.changeservice.change.features.queries.get_attachment_by_id.adapter.in.web;

import org.dxc.changeservice.change.adapter.in.web.security.ChangeReadAccessAuthorizer;
import org.dxc.changeservice.change.features.queries.get_attachment_by_id.application.GetAttachmentByIdQuery;
import org.dxc.changeservice.change.features.queries.get_attachment_by_id.application.port.in.IGetAttachmentByIdHandler;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("GetAttachmentByIdController web adapter")
@WebMvcTest(GetAttachmentByIdController.class)
class GetAttachmentByIdControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IGetAttachmentByIdHandler handler;

    @MockitoBean
    private ChangeReadAccessAuthorizer accessAuthorizer;

    @Test
    void given_authorized_change_lead_when_attachment_requested_then_redirects_with_307_and_location_header() throws Exception {
        UUID changeId = UUID.randomUUID();
        UUID attachmentId = UUID.randomUUID();
        String presignedUrl = "https://storage.example.com/change-service-attachments/spec.pdf?token=abc";

        when(handler.handle(any(GetAttachmentByIdQuery.class))).thenReturn(presignedUrl);

        mockMvc.perform(get("/api/v1/changes/{changeId}/attachments/{attachmentId}", changeId, attachmentId)
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD")))
                .andExpect(status().isTemporaryRedirect())
                .andExpect(header().string("Location", presignedUrl));

        ArgumentCaptor<GetAttachmentByIdQuery> captor = ArgumentCaptor.forClass(GetAttachmentByIdQuery.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().attachmentId()).isEqualTo(attachmentId);
    }

    @Test
    void given_attachment_not_found_when_attachment_requested_then_returns_404() throws Exception {
        UUID changeId = UUID.randomUUID();
        UUID attachmentId = UUID.randomUUID();

        when(handler.handle(any(GetAttachmentByIdQuery.class)))
                .thenThrow(new ResourceNotFoundException("Attachment", attachmentId));

        mockMvc.perform(get("/api/v1/changes/{changeId}/attachments/{attachmentId}", changeId, attachmentId)
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD")))
                .andExpect(status().isNotFound());
    }

    @Test
    void given_unauthenticated_request_when_attachment_requested_then_returns_unauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/changes/{changeId}/attachments/{attachmentId}", UUID.randomUUID(), UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void given_unauthorized_role_when_attachment_requested_then_returns_forbidden() throws Exception {
        mockMvc.perform(get("/api/v1/changes/{changeId}/attachments/{attachmentId}", UUID.randomUUID(), UUID.randomUUID())
                        .with(jwtWithRole("unauthorized-user", "GUEST")))
                .andExpect(status().isForbidden());
    }
}
