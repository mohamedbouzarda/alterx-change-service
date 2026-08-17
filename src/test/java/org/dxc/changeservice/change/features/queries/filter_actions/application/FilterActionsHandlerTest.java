package org.dxc.changeservice.change.features.queries.filter_actions.application;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.features.queries.filter_actions.application.dtos.ActionSummaryResponse;
import org.dxc.changeservice.change.features.queries.common.ports.out.IChangeExistenceQuery;
import org.dxc.changeservice.change.features.queries.filter_actions.application.projections.ActionSummaryProjection;
import org.dxc.changeservice.change.features.queries.filter_actions.application.port.out.IFilterActions;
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

@DisplayName("Filter actions feature")
@ExtendWith(MockitoExtension.class)
class FilterActionsHandlerTest {

    @Mock
    private IChangeExistenceQuery changeExistenceQuery;

    @Mock
    private IFilterActions filterActions;

    @InjectMocks
    private FilterActionsHandler handler;

    @Test
    void given_filter_when_handle_then_projection_page_is_mapped_to_response_page() {
        PageQuery pageQuery = new PageQuery(0, 10, List.of(SortQuery.asc("title")));
        ActionFilter filter = ActionFilter.builder().status(ActionStatus.IN_REVIEW).build();
        ActionSummaryProjection projection = mock(ActionSummaryProjection.class);
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        when(projection.getId()).thenReturn(actionId);
        when(projection.getTitle()).thenReturn("Action title");
        when(projection.getStatus()).thenReturn(ActionStatus.IN_REVIEW);
        when(projection.getCreatedAt()).thenReturn(Instant.parse("2026-05-25T08:00:00Z"));
        when(projection.getAssignmentCount()).thenReturn(1L);
        when(projection.getPendingAssignmentCount()).thenReturn(1L);
        when(changeExistenceQuery.existsById(changeId)).thenReturn(true);
        when(filterActions.filter(changeId, filter, pageQuery))
                .thenReturn(new PageResult<>(List.of(projection), 0, 10, 1, pageQuery.sorts()));

        PageResponse<ActionSummaryResponse> response = handler.handle(new FilterActionsQuery(changeId, filter, pageQuery));

        assertThat(response.pageNumber()).isZero();
        assertThat(response.pageSize()).isEqualTo(10);
        assertThat(response.totalElements()).isEqualTo(1);
        assertThat(response.totalPages()).isEqualTo(1);
        assertThat(response.hasNext()).isFalse();
        assertThat(response.sort()).singleElement().satisfies(sort -> {
            assertThat(sort.field()).isEqualTo("title");
            assertThat(sort.direction()).isEqualTo("ASC");
        });
        assertThat(response.content()).singleElement().satisfies(action -> {
            assertThat(action.id()).isEqualTo(actionId);
            assertThat(action.title()).isEqualTo("Action title");
            assertThat(action.status()).isEqualTo(ActionStatus.IN_REVIEW.name());
            assertThat(action.assignmentCount()).isEqualTo(1);
            assertThat(action.pendingAssignmentCount()).isEqualTo(1);
        });
        verify(filterActions).filter(changeId, filter, pageQuery);
    }

    @Test
    void given_filter_with_no_matching_actions_when_handle_then_empty_response_preserves_pagination_metadata() {
        PageQuery pageQuery = new PageQuery(2, 5, List.of(SortQuery.desc("createdAt")));
        ActionFilter filter = ActionFilter.builder().status(ActionStatus.DONE).build();
        UUID changeId = UUID.randomUUID();
        when(changeExistenceQuery.existsById(changeId)).thenReturn(true);
        when(filterActions.filter(changeId, filter, pageQuery))
                .thenReturn(new PageResult<>(List.of(), 2, 5, 16, pageQuery.sorts()));

        PageResponse<ActionSummaryResponse> response = handler.handle(new FilterActionsQuery(changeId, filter, pageQuery));

        assertThat(response.content()).isEmpty();
        assertThat(response.pageNumber()).isEqualTo(2);
        assertThat(response.pageSize()).isEqualTo(5);
        assertThat(response.totalElements()).isEqualTo(16);
        assertThat(response.totalPages()).isEqualTo(4);
        assertThat(response.hasNext()).isTrue();
        assertThat(response.sort()).singleElement().satisfies(sort -> {
            assertThat(sort.field()).isEqualTo("createdAt");
            assertThat(sort.direction()).isEqualTo("DESC");
        });
        verify(filterActions).filter(changeId, filter, pageQuery);
    }

    @Test
    void given_unknown_change_when_listing_nested_actions_then_not_found_is_returned() {
        UUID changeId = UUID.randomUUID();
        ActionFilter filter = ActionFilter.empty();
        when(changeExistenceQuery.existsById(changeId)).thenReturn(false);

        assertThatThrownBy(() -> handler.handle(new FilterActionsQuery(changeId, filter, PageQuery.of(0, 20))))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(filterActions, never()).filter(
                any(),
                any(),
                any());
    }
}
