package org.dxc.changeservice.change.features.queries.filter_pending_team_lead_decisions.adapter.in.web;

import org.dxc.changeservice.change.features.queries.filter_pending_team_lead_decisions.application.FilterPendingTeamLeadDecisionsQuery;
import org.dxc.changeservice.change.features.queries.filter_pending_team_lead_decisions.application.dtos.PendingTeamLeadDecisionResponse;
import org.dxc.changeservice.change.features.queries.filter_pending_team_lead_decisions.application.port.in.IFilterPendingTeamLeadDecisionsHandler;
import org.dxc.changeservice.shared.pagination.PageResult;
import org.dxc.changeservice.shared.pagination.SortQuery;
import org.dxc.changeservice.shared.pagination.dtos.PageResponse;
import org.dxc.changeservice.testsupport.WebAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("FilterPendingTeamLeadDecisionsController web adapter")
@WebMvcTest(FilterPendingTeamLeadDecisionsController.class)
class FilterPendingTeamLeadDecisionsControllerTest extends WebAdapterTestSupport {

    private static final String PATH = "/api/v1/changes/pending-team-lead-decisions";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IFilterPendingTeamLeadDecisionsHandler handler;

    @Test
    void given_authenticated_team_lead_when_listing_then_the_token_subject_is_the_only_identity_used() throws Exception {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        PendingTeamLeadDecisionResponse item = new PendingTeamLeadDecisionResponse(
                UUID.randomUUID(), Instant.parse("2026-01-01T10:00:00Z"),
                changeId, "CHG-202601-0001", "Replace gateway", actionId, "ACT-0001", "Cut over traffic");
        when(handler.handle(any())).thenReturn(PageResponse.from(
                new PageResult<>(List.of(item), 0, 20, 1, List.of(SortQuery.asc("assignedAt")))));

        mockMvc.perform(get(PATH)
                        .with(jwtWithRole("team-lead-1", "TEAM_LEAD"))
                        .param("teamLeadId", "someone-else"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].changeKey").value("CHG-202601-0001"))
                .andExpect(jsonPath("$.content[0].actionId").value(actionId.toString()));

        ArgumentCaptor<FilterPendingTeamLeadDecisionsQuery> captor =
                ArgumentCaptor.forClass(FilterPendingTeamLeadDecisionsQuery.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().teamLeadId()).isEqualTo("team-lead-1");
        assertThat(captor.getValue().pageRequest().pageNumber()).isZero();
        assertThat(captor.getValue().pageRequest().pageSize()).isEqualTo(20);
    }

    @Test
    void given_a_change_lead_when_listing_then_access_is_forbidden() throws Exception {
        mockMvc.perform(get(PATH).with(jwtWithRole("change-lead-1", "CHANGE_LEAD")))
                .andExpect(status().isForbidden());

        verifyNoInteractions(handler);
    }

    @Test
    void given_an_oversized_page_when_listing_then_the_request_is_rejected() throws Exception {
        mockMvc.perform(get(PATH)
                        .with(jwtWithRole("team-lead-1", "TEAM_LEAD"))
                        .param("size", "101"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(handler);
    }
}
