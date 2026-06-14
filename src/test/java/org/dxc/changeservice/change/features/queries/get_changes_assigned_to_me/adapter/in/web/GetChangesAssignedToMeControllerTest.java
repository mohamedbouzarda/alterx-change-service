package org.dxc.changeservice.change.features.queries.get_changes_assigned_to_me.adapter.in.web;

import org.dxc.changeservice.change.features.queries.common.dtos.ChangeSummaryResponse;
import org.dxc.changeservice.change.features.queries.get_changes_assigned_to_me.application.GetChangesAssignedToMeQuery;
import org.dxc.changeservice.change.features.queries.get_changes_assigned_to_me.application.port.in.IGetChangesAssignedToMeHandler;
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

@DisplayName("GetChangesAssignedToMeController web adapter")
@WebMvcTest(GetChangesAssignedToMeController.class)
class GetChangesAssignedToMeControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IGetChangesAssignedToMeHandler handler;

    @Test
    void given_authenticated_team_lead_when_assigned_changes_are_requested_then_query_is_forwarded() throws Exception {
        when(handler.handle(any(GetChangesAssignedToMeQuery.class))).thenReturn(
                new PageResponse<ChangeSummaryResponse>(List.of(), 1, 10, 0, 0, false, List.of()));

        mockMvc.perform(get("/api/v1/changes/assigned-to-me")
                        .param("page", "1")
                        .param("size", "10")
                        .with(jwtWithRole("team-lead-1", "TEAM_LEAD")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pageNumber").value(1))
                .andExpect(jsonPath("$.pageSize").value(10));

        ArgumentCaptor<GetChangesAssignedToMeQuery> captor = ArgumentCaptor.forClass(GetChangesAssignedToMeQuery.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().teamLeadId()).isEqualTo("team-lead-1");
        assertThat(captor.getValue().pageRequest().pageNumber()).isEqualTo(1);
        assertThat(captor.getValue().pageRequest().pageSize()).isEqualTo(10);
    }
}
