package org.dxc.changeservice.change.features.queries.filter_changes.adapter.in.web;

import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.features.queries.shared.application.dtos.ChangeSummaryResponse;
import org.dxc.changeservice.change.features.queries.filter_changes.application.FilterChangesQuery;
import org.dxc.changeservice.change.features.queries.filter_changes.application.ChangeReadScope;
import org.dxc.changeservice.change.features.queries.filter_changes.application.port.in.IFilterChangesHandler;
import org.dxc.changeservice.change.adapter.in.web.security.ChangeReadAccessAuthorizer;
import org.dxc.changeservice.shared.pagination.dtos.PageResponse;
import org.dxc.changeservice.shared.pagination.SortDirection;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("FilterChangesController web adapter")
@WebMvcTest(FilterChangesController.class)
class FilterChangesControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IFilterChangesHandler handler;

    @MockitoBean
    private ChangeReadAccessAuthorizer accessAuthorizer;

    @Test
    void given_authenticated_change_lead_and_filter_Changes_params_when_changes_are_filtered_then_query_is_forwarded() throws Exception {
        when(handler.handle(any(FilterChangesQuery.class))).thenReturn(
                new PageResponse<ChangeSummaryResponse>(List.of(), 1, 10, 0, 0, false, List.of()));
        when(accessAuthorizer.readScope(any(), any())).thenReturn(ChangeReadScope.fullAccess());

        mockMvc.perform(get("/api/v1/changes")
                        .param("status", "draft")
                        .param("changeLeadId", "change-lead-1")
                        .param("keyContains", "202605-0001")
                        .param("titleContains", "ERP")
                        .param("page", "1")
                        .param("size", "10")
                        .param("sort", "createdAt,desc")
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD")))
                .andExpect(status().isOk());

        ArgumentCaptor<FilterChangesQuery> captor = ArgumentCaptor.forClass(FilterChangesQuery.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().filter().status()).isEqualTo(ChangeStatus.DRAFT);
        assertThat(captor.getValue().filter().changeLeadId()).isEqualTo("change-lead-1");
        assertThat(captor.getValue().filter().keyContains()).isEqualTo("202605-0001");
        assertThat(captor.getValue().filter().titleContains()).isEqualTo("ERP");
        assertThat(captor.getValue().pageRequest().pageNumber()).isEqualTo(1);
        assertThat(captor.getValue().pageRequest().pageSize()).isEqualTo(10);
        assertThat(captor.getValue().pageRequest().sorts().getFirst().field()).isEqualTo("createdAt");
        assertThat(captor.getValue().pageRequest().sorts().getFirst().direction()).isEqualTo(SortDirection.DESC);
        assertThat(captor.getValue().readScope()).isEqualTo(ChangeReadScope.fullAccess());
    }

    @Test
    void given_filter_Changes_params_without_pagination_when_changes_are_filtered_then_default_pagination_is_used() throws Exception {
        when(handler.handle(any(FilterChangesQuery.class))).thenReturn(
                new PageResponse<ChangeSummaryResponse>(List.of(), 0, 20, 0, 0, false, List.of()));
        when(accessAuthorizer.readScope(any(), any())).thenReturn(ChangeReadScope.fullAccess());

        mockMvc.perform(get("/api/v1/changes")
                        .param("status", "awaiting_scheduling")
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD")))
                .andExpect(status().isOk());

        ArgumentCaptor<FilterChangesQuery> captor = ArgumentCaptor.forClass(FilterChangesQuery.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().filter().status()).isEqualTo(ChangeStatus.AWAITING_SCHEDULING);
        assertThat(captor.getValue().pageRequest().pageNumber()).isZero();
        assertThat(captor.getValue().pageRequest().pageSize()).isEqualTo(20);
    }

    @Test
    void given_invalid_pagination_when_changes_are_filtered_then_bad_request_is_returned() throws Exception {
        mockMvc.perform(get("/api/v1/changes")
                        .param("page", "-1")
                        .param("size", "101")
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD")))
                .andExpect(status().isBadRequest());
    }
}
