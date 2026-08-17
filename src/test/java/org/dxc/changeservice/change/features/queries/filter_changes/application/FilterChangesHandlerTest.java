package org.dxc.changeservice.change.features.queries.filter_changes.application;

import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.change.features.queries.common.dtos.ChangeSummaryResponse;
import org.dxc.changeservice.change.features.queries.common.projections.ChangeSummaryProjection;
import org.dxc.changeservice.change.features.queries.filter_changes.application.port.out.IFilterChanges;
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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.dxc.changeservice.change.features.queries.filter_changes.application.ChangeReadScope;

@DisplayName("Filter changes feature")
@ExtendWith(MockitoExtension.class)
class FilterChangesHandlerTest {

    @Mock
    private IFilterChanges filterChanges;

    @InjectMocks
    private FilterChangesHandler handler;

    @Test
    void given_filter_when_handle_then_projection_page_is_mapped_to_response_page() {
        PageQuery pageQuery = new PageQuery(0, 10, List.of(SortQuery.desc("createdAt")));
        ChangeFilter filter = ChangeFilter.builder().status(ChangeStatus.DRAFT).build();
        ChangeSummaryProjection projection = mock(ChangeSummaryProjection.class);
        UUID changeId = UUID.randomUUID();
        when(projection.getId()).thenReturn(changeId);
        when(projection.getChangeKey()).thenReturn("CHG-202605-0001");
        when(projection.getTitle()).thenReturn("Change title");
        when(projection.getStatus()).thenReturn(ChangeStatus.DRAFT);
        when(projection.getRiskLevel()).thenReturn(RiskLevel.HIGH);
        when(projection.getRiskScore()).thenReturn(12);
        when(projection.getChangeLeadId()).thenReturn("change-lead-1");
        when(projection.getCreatedAt()).thenReturn(Instant.parse("2026-05-25T08:00:00Z"));
        when(projection.getActionCount()).thenReturn(2L);
        when(projection.getAttachmentCount()).thenReturn(1L);
        when(filterChanges.filter(filter, ChangeReadScope.fullAccess(), pageQuery))
                .thenReturn(new PageResult<>(List.of(projection), 0, 10, 1, pageQuery.sorts()));

        PageResponse<ChangeSummaryResponse> response = handler.handle(new FilterChangesQuery(filter, pageQuery));

        assertThat(response.pageNumber()).isZero();
        assertThat(response.pageSize()).isEqualTo(10);
        assertThat(response.totalElements()).isEqualTo(1);
        assertThat(response.totalPages()).isEqualTo(1);
        assertThat(response.hasNext()).isFalse();
        assertThat(response.sort()).singleElement().satisfies(sort -> {
            assertThat(sort.field()).isEqualTo("createdAt");
            assertThat(sort.direction()).isEqualTo("DESC");
        });
        assertThat(response.content()).singleElement().satisfies(change -> {
            assertThat(change.id()).isEqualTo(changeId);
            assertThat(change.key()).isEqualTo("CHG-202605-0001");
            assertThat(change.title()).isEqualTo("Change title");
            assertThat(change.status()).isEqualTo(ChangeStatus.DRAFT.name());
            assertThat(change.riskLevel()).isEqualTo(RiskLevel.HIGH.name());
            assertThat(change.actionCount()).isEqualTo(2);
            assertThat(change.attachmentCount()).isEqualTo(1);
        });
        verify(filterChanges).filter(filter, ChangeReadScope.fullAccess(), pageQuery);
    }

    @Test
    void given_filter_with_no_matching_changes_when_handle_then_empty_response_preserves_pagination_metadata() {
        PageQuery pageQuery = new PageQuery(1, 10, List.of(SortQuery.asc("changeKey")));
        ChangeFilter filter = ChangeFilter.builder().status(ChangeStatus.COMPLETED).build();
        when(filterChanges.filter(filter, ChangeReadScope.fullAccess(), pageQuery))
                .thenReturn(new PageResult<>(List.of(), 1, 10, 25, pageQuery.sorts()));

        PageResponse<ChangeSummaryResponse> response = handler.handle(new FilterChangesQuery(filter, pageQuery));

        assertThat(response.content()).isEmpty();
        assertThat(response.pageNumber()).isEqualTo(1);
        assertThat(response.pageSize()).isEqualTo(10);
        assertThat(response.totalElements()).isEqualTo(25);
        assertThat(response.totalPages()).isEqualTo(3);
        assertThat(response.hasNext()).isTrue();
        assertThat(response.sort()).singleElement().satisfies(sort -> {
            assertThat(sort.field()).isEqualTo("changeKey");
            assertThat(sort.direction()).isEqualTo("ASC");
        });
        verify(filterChanges).filter(filter, ChangeReadScope.fullAccess(), pageQuery);
    }
}
