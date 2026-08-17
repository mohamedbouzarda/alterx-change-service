package org.dxc.changeservice.change.features.queries.filter_review_assignments.application;

import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.dtos.ReviewAssignmentSummaryResponse;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.port.out.IActionBelongsToChangeQuery;
import org.dxc.changeservice.change.features.queries.common.ports.out.IChangeExistenceQuery;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.projections.ReviewAssignmentSummaryProjection;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.port.out.IFilterReviewAssignments;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.query.dtos.PageResponse;
import org.dxc.changeservice.seedwork.query.pagination.PageQuery;
import org.dxc.changeservice.seedwork.query.pagination.PageResult;
import org.dxc.changeservice.seedwork.query.pagination.SortQuery;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("Filter review assignments feature")
@ExtendWith(MockitoExtension.class)
class FilterReviewAssignmentsHandlerTest {

    @Mock
    private IChangeExistenceQuery changeExistenceQuery;

    @Mock
    private IActionBelongsToChangeQuery actionBelongsToChangeQuery;

    @Mock
    private IFilterReviewAssignments filterReviewAssignments;

    @InjectMocks
    private FilterReviewAssignmentsHandler handler;

    @Test
    void given_filter_when_handle_then_projection_page_is_mapped_to_response_page() {
        PageQuery pageQuery = new PageQuery(0, 10, List.of(SortQuery.desc("assignedAt")));
        ReviewAssignmentFilter filter = ReviewAssignmentFilter.builder().teamLeadId("team-lead-1").build();
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        ReviewAssignmentSummaryProjection projection = mock(ReviewAssignmentSummaryProjection.class);
        UUID assignmentId = UUID.randomUUID();
        when(projection.getId()).thenReturn(assignmentId);
        when(projection.getTeamLeadId()).thenReturn("team-lead-1");
        when(projection.getAssignedAt()).thenReturn(Instant.parse("2026-05-25T08:00:00Z"));
        when(projection.getReviewDecision()).thenReturn(ReviewDecision.APPROVED);
        when(projection.getJustification()).thenReturn("Approved");
        when(changeExistenceQuery.existsById(changeId)).thenReturn(true);
        when(actionBelongsToChangeQuery.existsByIdAndChangeId(actionId, changeId)).thenReturn(true);
        when(filterReviewAssignments.filter(changeId, actionId, filter, pageQuery))
                .thenReturn(new PageResult<>(List.of(projection), 0, 10, 1, pageQuery.sorts()));

        PageResponse<ReviewAssignmentSummaryResponse> response = handler.handle(
                new FilterReviewAssignmentsQuery(changeId, actionId, filter, pageQuery));

        assertThat(response.pageNumber()).isZero();
        assertThat(response.pageSize()).isEqualTo(10);
        assertThat(response.totalElements()).isEqualTo(1);
        assertThat(response.totalPages()).isEqualTo(1);
        assertThat(response.hasNext()).isFalse();
        assertThat(response.sort()).singleElement().satisfies(sort -> {
            assertThat(sort.field()).isEqualTo("assignedAt");
            assertThat(sort.direction()).isEqualTo("DESC");
        });
        assertThat(response.content()).singleElement().satisfies(assignment -> {
            assertThat(assignment.id()).isEqualTo(assignmentId);
            assertThat(assignment.teamLeadId()).isEqualTo("team-lead-1");
            assertThat(assignment.decision()).isEqualTo(ReviewDecision.APPROVED.name());
            assertThat(assignment.justification()).isEqualTo("Approved");
            assertThat(assignment.isPending()).isFalse();
        });
        verify(filterReviewAssignments).filter(changeId, actionId, filter, pageQuery);
    }

    @Test
    void given_filter_with_no_matching_assignments_when_handle_then_empty_response_preserves_pagination_metadata() {
        PageQuery pageQuery = new PageQuery(1, 20, List.of(SortQuery.asc("teamLeadId")));
        ReviewAssignmentFilter filter = ReviewAssignmentFilter.builder().teamLeadId("team-lead-2").build();
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        when(changeExistenceQuery.existsById(changeId)).thenReturn(true);
        when(actionBelongsToChangeQuery.existsByIdAndChangeId(actionId, changeId)).thenReturn(true);
        when(filterReviewAssignments.filter(changeId, actionId, filter, pageQuery))
                .thenReturn(new PageResult<>(List.of(), 1, 20, 45, pageQuery.sorts()));

        PageResponse<ReviewAssignmentSummaryResponse> response =
                handler.handle(new FilterReviewAssignmentsQuery(changeId, actionId, filter, pageQuery));

        assertThat(response.content()).isEmpty();
        assertThat(response.pageNumber()).isEqualTo(1);
        assertThat(response.pageSize()).isEqualTo(20);
        assertThat(response.totalElements()).isEqualTo(45);
        assertThat(response.totalPages()).isEqualTo(3);
        assertThat(response.hasNext()).isTrue();
        assertThat(response.sort()).singleElement().satisfies(sort -> {
            assertThat(sort.field()).isEqualTo("teamLeadId");
            assertThat(sort.direction()).isEqualTo("ASC");
        });
        verify(filterReviewAssignments).filter(changeId, actionId, filter, pageQuery);
    }

    @Test
    void given_action_from_another_change_when_listing_nested_assignments_then_not_found_is_returned() {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        ReviewAssignmentFilter filter = ReviewAssignmentFilter.empty();
        when(changeExistenceQuery.existsById(changeId)).thenReturn(true);
        when(actionBelongsToChangeQuery.existsByIdAndChangeId(actionId, changeId)).thenReturn(false);

        assertThatThrownBy(() -> handler.handle(
                new FilterReviewAssignmentsQuery(changeId, actionId, filter, PageQuery.of(0, 20))))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(filterReviewAssignments, never()).filter(
                any(),
                any(),
                any(),
                any());
    }
}
