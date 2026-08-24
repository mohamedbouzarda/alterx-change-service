package org.dxc.changeservice.change.features.queries.get_change_attachments.adapter.in.web;

import org.dxc.changeservice.change.features.queries.get_change_attachments.application.dtos.AttachmentResponse;
import org.dxc.changeservice.change.features.queries.get_change_attachments.application.GetChangeAttachmentsQuery;
import org.dxc.changeservice.change.features.queries.get_change_attachments.application.port.in.IGetChangeAttachmentsHandler;
import org.dxc.changeservice.change.adapter.in.web.security.ChangeReadAccessAuthorizer;
import org.dxc.changeservice.seedwork.pagination.dtos.PageResponse;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("GetChangeAttachmentsController web adapter")
@WebMvcTest(GetChangeAttachmentsController.class)
class GetChangeAttachmentsControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IGetChangeAttachmentsHandler handler;

    @MockitoBean
    private ChangeReadAccessAuthorizer accessAuthorizer;

    @Test
    void given_authorized_change_lead_when_attachment_metadata_is_requested_then_nested_query_is_forwarded() throws Exception {
        UUID changeId = UUID.randomUUID();
        when(handler.handle(any(GetChangeAttachmentsQuery.class))).thenReturn(
                new PageResponse<AttachmentResponse>(List.of(), 1, 10, 0, 0, false, List.of()));

        mockMvc.perform(get("/api/v1/changes/{changeId}/attachments", changeId)
                        .param("page", "1")
                        .param("size", "10")
                        .param("sort", "name,asc")
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD")))
                .andExpect(status().isOk());

        ArgumentCaptor<GetChangeAttachmentsQuery> captor = ArgumentCaptor.forClass(GetChangeAttachmentsQuery.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().pageRequest().pageNumber()).isEqualTo(1);
        assertThat(captor.getValue().pageRequest().pageSize()).isEqualTo(10);
    }

    @Test
    void given_invalid_pagination_when_attachment_metadata_is_requested_then_bad_request_is_returned() throws Exception {
        mockMvc.perform(get("/api/v1/changes/{changeId}/attachments", UUID.randomUUID())
                        .param("size", "101")
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD")))
                .andExpect(status().isBadRequest());
    }
}
