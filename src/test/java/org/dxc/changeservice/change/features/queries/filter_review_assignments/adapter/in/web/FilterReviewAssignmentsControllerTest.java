package org.dxc.changeservice.change.features.queries.filter_review_assignments.adapter.in.web;

import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.dtos.ReviewAssignmentSummaryResponse;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.FilterReviewAssignmentsQuery;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.port.in.IFilterReviewAssignmentsHandler;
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

@DisplayName("FilterReviewAssignmentsController web adapter")
@WebMvcTest(FilterReviewAssignmentsController.class)
class FilterReviewAssignmentsControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IFilterReviewAssignmentsHandler handler;

    @MockitoBean
    private ChangeReadAccessAuthorizer accessAuthorizer;

    @Test
    void given_authenticated_change_lead_and_action_filter_route_when_assignments_are_filtered_then_query_is_forwarded() throws Exception {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        when(handler.handle(any(FilterReviewAssignmentsQuery.class))).thenReturn(
                new PageResponse<ReviewAssignmentSummaryResponse>(List.of(), 0, 20, 0, 0, false, List.of()));

        mockMvc.perform(get("/api/v1/changes/{changeId}/actions/{actionId}/review-assignments", changeId, actionId)
                        .param("teamLeadId", "team-lead-1")
                        .param("isPending", "false")
                        .param("decision", "approved")
                        .param("page", "0")
                        .param("size", "20")
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD")))
                .andExpect(status().isOk());

        ArgumentCaptor<FilterReviewAssignmentsQuery> captor = ArgumentCaptor.forClass(FilterReviewAssignmentsQuery.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().actionId()).isEqualTo(actionId);
        assertThat(captor.getValue().filter().teamLeadId()).isEqualTo("team-lead-1");
        assertThat(captor.getValue().filter().isPending()).isFalse();
        assertThat(captor.getValue().filter().decision()).isEqualTo(ReviewDecision.APPROVED);
        assertThat(captor.getValue().pageRequest().pageSize()).isEqualTo(20);
        verify(accessAuthorizer).authorizeChangeId(any(), any(), eq(changeId));
    }

    @Test
    void given_action_assignment_request_without_pagination_when_assignments_are_listed_then_default_pagination_is_used() throws Exception {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        when(handler.handle(any(FilterReviewAssignmentsQuery.class))).thenReturn(
                new PageResponse<ReviewAssignmentSummaryResponse>(List.of(), 0, 20, 0, 0, false, List.of()));

        mockMvc.perform(get("/api/v1/changes/{changeId}/actions/{actionId}/review-assignments", changeId, actionId)
                        .param("isPending", "true")
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD")))
                .andExpect(status().isOk());

        ArgumentCaptor<FilterReviewAssignmentsQuery> captor =
                ArgumentCaptor.forClass(FilterReviewAssignmentsQuery.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().actionId()).isEqualTo(actionId);
        assertThat(captor.getValue().filter().isPending()).isTrue();
        assertThat(captor.getValue().pageRequest().pageNumber()).isZero();
        assertThat(captor.getValue().pageRequest().pageSize()).isEqualTo(20);
        verify(accessAuthorizer).authorizeChangeId(any(), any(), eq(changeId));
    }

    @Test
    void given_invalid_pagination_when_assignments_are_filtered_then_bad_request_is_returned() throws Exception {
        mockMvc.perform(get(
                        "/api/v1/changes/{changeId}/actions/{actionId}/review-assignments",
                        UUID.randomUUID(),
                        UUID.randomUUID())
                        .param("page", "-1")
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD")))
                .andExpect(status().isBadRequest());
    }
}
