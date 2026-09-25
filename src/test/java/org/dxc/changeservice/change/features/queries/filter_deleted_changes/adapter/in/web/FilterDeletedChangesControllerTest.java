package org.dxc.changeservice.change.features.queries.filter_deleted_changes.adapter.in.web;

import org.dxc.changeservice.change.features.queries.filter_deleted_changes.application.FilterDeletedChangesQuery;
import org.dxc.changeservice.change.features.queries.filter_deleted_changes.application.port.in.IFilterDeletedChangesHandler;
import org.dxc.changeservice.change.features.queries.filter_deleted_changes.application.dtos.DeletedChangeSummaryResponse;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("FilterDeletedChangesController web adapter")
@WebMvcTest(FilterDeletedChangesController.class)
class FilterDeletedChangesControllerTest extends WebAdapterTestSupport {
    @Autowired private MockMvc mockMvc;
    @MockitoBean private IFilterDeletedChangesHandler handler;

    @Test
    void given_change_lead_and_deleted_filters_when_listed_then_trusted_identity_and_filter_are_forwarded() throws Exception {
        when(handler.handle(any(FilterDeletedChangesQuery.class)))
                .thenReturn(new PageResponse<DeletedChangeSummaryResponse>(List.of(), 1, 10, 0, 0, false, List.of()));

        mockMvc.perform(get("/api/v1/changes/deleted")
                        .param("titleContains", "gateway")
                        .param("deletedAfter", "2026-09-01T00:00:00Z")
                        .param("deletedBefore", "2026-09-02T00:00:00Z")
                        .param("page", "1").param("size", "10").param("sort", "deletedAt,desc")
                        .with(jwtWithRole("lead-1", "CHANGE_LEAD")))
                .andExpect(status().isOk());

        ArgumentCaptor<FilterDeletedChangesQuery> captor = ArgumentCaptor.forClass(FilterDeletedChangesQuery.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeLeadId()).isEqualTo("lead-1");
        assertThat(captor.getValue().filter().titleContains()).isEqualTo("gateway");
        assertThat(captor.getValue().filter().deletedAfter()).isEqualTo(Instant.parse("2026-09-01T00:00:00Z"));
        assertThat(captor.getValue().pageRequest().sorts().getFirst().field()).isEqualTo("deletedAt");
    }

    @Test
    void given_non_change_lead_when_listing_deleted_changes_then_access_is_forbidden() throws Exception {
        mockMvc.perform(get("/api/v1/changes/deleted").with(jwtWithRole("team-lead-1", "TEAM_LEAD")))
                .andExpect(status().isForbidden());
    }
}
