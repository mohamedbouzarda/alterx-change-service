package org.dxc.changeservice.change.features.queries.get_my_changes.adapter.in.web;

import org.dxc.changeservice.change.features.queries.common.dtos.ChangeSummaryResponse;
import org.dxc.changeservice.change.features.queries.get_my_changes.application.GetMyChangesQuery;
import org.dxc.changeservice.change.features.queries.get_my_changes.application.port.in.IGetMyChangesHandler;
import org.dxc.changeservice.seedwork.query.dtos.PageResponse;
import org.dxc.changeservice.testsupport.WebAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("GetMyChangesController web adapter")
@WebMvcTest(GetMyChangesController.class)
class GetMyChangesControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IGetMyChangesHandler handler;

    @Test
    void given_authenticated_change_lead_when_my_changes_are_requested_then_query_is_forwarded() throws Exception {
        when(handler.handle(any(GetMyChangesQuery.class))).thenReturn(
                new PageResponse<ChangeSummaryResponse>(List.of(), 2, 5, 0, 0, false, List.of()));

        mockMvc.perform(get("/api/v1/changes/my")
                        .param("page", "2")
                        .param("size", "5")
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pageNumber").value(2))
                .andExpect(jsonPath("$.pageSize").value(5));

        ArgumentCaptor<GetMyChangesQuery> captor = ArgumentCaptor.forClass(GetMyChangesQuery.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeLeadId()).isEqualTo("change-lead-1");
        assertThat(captor.getValue().pageRequest().pageNumber()).isEqualTo(2);
        assertThat(captor.getValue().pageRequest().pageSize()).isEqualTo(5);
    }
}
