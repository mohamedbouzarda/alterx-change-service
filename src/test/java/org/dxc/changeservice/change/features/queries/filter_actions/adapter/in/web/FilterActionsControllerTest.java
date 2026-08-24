package org.dxc.changeservice.change.features.queries.filter_actions.adapter.in.web;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.features.queries.filter_actions.application.dtos.ActionSummaryResponse;
import org.dxc.changeservice.change.features.queries.filter_actions.application.FilterActionsQuery;
import org.dxc.changeservice.change.features.queries.filter_actions.application.port.in.IFilterActionsHandler;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("FilterActionsController web adapter")
@WebMvcTest(FilterActionsController.class)
class FilterActionsControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IFilterActionsHandler handler;

    @MockitoBean
    private ChangeReadAccessAuthorizer accessAuthorizer;

    @Test
    void given_authenticated_team_lead_and_change_filter_route_when_actions_are_filtered_then_query_is_forwarded() throws Exception {
        UUID changeId = UUID.randomUUID();
        when(handler.handle(any(FilterActionsQuery.class))).thenReturn(
                new PageResponse<ActionSummaryResponse>(List.of(), 0, 20, 0, 0, false, List.of()));

        mockMvc.perform(get("/api/v1/changes/{changeId}/actions", changeId)
                        .param("status", "done")
                        .param("hasPendingAssignment", "false")
                        .param("titleContains", "Deploy")
                        .param("page", "0")
                        .param("size", "20")
                        .with(jwtWithRole("team-lead-1", "TEAM_LEAD")))
                .andExpect(status().isOk());

        ArgumentCaptor<FilterActionsQuery> captor = ArgumentCaptor.forClass(FilterActionsQuery.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().filter().status()).isEqualTo(ActionStatus.DONE);
        assertThat(captor.getValue().filter().hasPendingAssignment()).isFalse();
        assertThat(captor.getValue().filter().titleContains()).isEqualTo("Deploy");
        assertThat(captor.getValue().pageRequest().pageNumber()).isZero();
        assertThat(captor.getValue().pageRequest().pageSize()).isEqualTo(20);
        verify(accessAuthorizer).authorizeChangeId(any(), any(), eq(changeId));
    }

    @Test
    void given_change_action_request_without_pagination_when_actions_are_listed_then_default_pagination_is_used() throws Exception {
        UUID changeId = UUID.randomUUID();
        when(handler.handle(any(FilterActionsQuery.class))).thenReturn(
                new PageResponse<ActionSummaryResponse>(List.of(), 0, 20, 0, 0, false, List.of()));

        mockMvc.perform(get("/api/v1/changes/{changeId}/actions", changeId)
                        .param("status", "in_review")
                        .with(jwtWithRole("team-lead-1", "TEAM_LEAD")))
                .andExpect(status().isOk());

        ArgumentCaptor<FilterActionsQuery> captor = ArgumentCaptor.forClass(FilterActionsQuery.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().filter().status()).isEqualTo(ActionStatus.IN_REVIEW);
        assertThat(captor.getValue().pageRequest().pageNumber()).isZero();
        assertThat(captor.getValue().pageRequest().pageSize()).isEqualTo(20);
        verify(accessAuthorizer).authorizeChangeId(any(), any(), eq(changeId));
    }

    @Test
    void given_invalid_pagination_when_actions_are_filtered_then_bad_request_is_returned() throws Exception {
        mockMvc.perform(get("/api/v1/changes/{changeId}/actions", UUID.randomUUID())
                        .param("size", "0")
                        .with(jwtWithRole("team-lead-1", "TEAM_LEAD")))
                .andExpect(status().isBadRequest());
    }
}
