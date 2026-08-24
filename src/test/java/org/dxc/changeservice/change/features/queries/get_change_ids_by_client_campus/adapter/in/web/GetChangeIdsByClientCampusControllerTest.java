package org.dxc.changeservice.change.features.queries.get_change_ids_by_client_campus.adapter.in.web;

import org.dxc.changeservice.change.features.queries.get_change_ids_by_client_campus.application.GetChangeIdsByClientCampusQuery;
import org.dxc.changeservice.change.features.queries.get_change_ids_by_client_campus.application.port.in.IGetChangeIdsByClientCampusHandler;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("Get change IDs by client campus web adapter")
@WebMvcTest(GetChangeIdsByClientCampusController.class)
class GetChangeIdsByClientCampusControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IGetChangeIdsByClientCampusHandler handler;

    @Test
    void given_change_service_internal_caller_when_change_ids_are_requested_then_query_is_forwarded() throws Exception {
        UUID changeId = UUID.randomUUID();
        when(handler.handle(any(GetChangeIdsByClientCampusQuery.class))).thenReturn(
                new PageResponse<>(List.of(changeId), 1, 50, 51, 2, true, List.of()));

        mockMvc.perform(get("/api/v1/changes/ids")
                        .param("clientCampusId", "campus-1")
                        .param("page", "1")
                        .param("size", "50")
                        .with(jwtWithRole("review-service", "CHANGE_SERVICE_INTERNAL_CALLER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0]").value(changeId.toString()))
                .andExpect(jsonPath("$.pageNumber").value(1))
                .andExpect(jsonPath("$.pageSize").value(50));

        ArgumentCaptor<GetChangeIdsByClientCampusQuery> captor =
                ArgumentCaptor.forClass(GetChangeIdsByClientCampusQuery.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().clientCampusId()).isEqualTo("campus-1");
        assertThat(captor.getValue().pageRequest().pageNumber()).isEqualTo(1);
        assertThat(captor.getValue().pageRequest().pageSize()).isEqualTo(50);
    }

    @Test
    void given_non_internal_caller_when_change_ids_are_requested_then_forbidden_is_returned() throws Exception {
        mockMvc.perform(get("/api/v1/changes/ids")
                        .param("clientCampusId", "campus-1")
                        .with(jwtWithRole("change-lead", "CHANGE_LEAD")))
                .andExpect(status().isForbidden());
    }
}
