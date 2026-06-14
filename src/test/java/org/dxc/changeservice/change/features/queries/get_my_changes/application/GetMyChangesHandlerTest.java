package org.dxc.changeservice.change.features.queries.get_my_changes.application;

import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.change.features.queries.common.dtos.ChangeSummaryResponse;
import org.dxc.changeservice.change.features.queries.common.projections.ChangeSummaryProjection;
import org.dxc.changeservice.change.features.queries.get_my_changes.application.port.out.IGetMyChanges;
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

@DisplayName("Get my changes feature")
@ExtendWith(MockitoExtension.class)
class GetMyChangesHandlerTest {

    @Mock
    private IGetMyChanges getMyChanges;

    @InjectMocks
    private GetMyChangesHandler handler;

    @Test
    void given_change_lead_id_when_handle_then_owned_changes_are_mapped_to_response_page() {
        PageQuery pageQuery = new PageQuery(0, 10, List.of(SortQuery.desc("createdAt")));
        ChangeSummaryProjection projection = changeProjection();
        when(getMyChanges.findByChangeLeadId("change-lead-1", pageQuery))
                .thenReturn(new PageResult<>(List.of(projection), 0, 10, 1, pageQuery.sorts()));

        PageResponse<ChangeSummaryResponse> response = handler.handle(new GetMyChangesQuery("change-lead-1", pageQuery));

        assertThat(response.content()).hasSize(1);
        assertThat(response.content().getFirst()).hasFieldOrPropertyWithValue("changeLeadId", "change-lead-1");
        assertThat(response.totalPages()).isEqualTo(1);
        assertThat(response.hasNext()).isFalse();
        assertThat(response.sort()).singleElement().satisfies(sort -> {
            assertThat(sort.field()).isEqualTo("createdAt");
            assertThat(sort.direction()).isEqualTo("DESC");
        });
        verify(getMyChanges).findByChangeLeadId("change-lead-1", pageQuery);
    }

    @Test
    void given_change_lead_with_no_changes_when_handle_then_empty_response_preserves_pagination_metadata() {
        PageQuery pageQuery = new PageQuery(1, 5, List.of(SortQuery.asc("changeKey")));
        when(getMyChanges.findByChangeLeadId("change-lead-2", pageQuery))
                .thenReturn(new PageResult<>(List.of(), 1, 5, 6, pageQuery.sorts()));

        PageResponse<ChangeSummaryResponse> response = handler.handle(new GetMyChangesQuery("change-lead-2", pageQuery));

        assertThat(response.content()).isEmpty();
        assertThat(response.pageNumber()).isEqualTo(1);
        assertThat(response.pageSize()).isEqualTo(5);
        assertThat(response.totalElements()).isEqualTo(6);
        assertThat(response.totalPages()).isEqualTo(2);
        assertThat(response.hasNext()).isFalse();
        assertThat(response.sort()).singleElement().satisfies(sort -> {
            assertThat(sort.field()).isEqualTo("changeKey");
            assertThat(sort.direction()).isEqualTo("ASC");
        });
        verify(getMyChanges).findByChangeLeadId("change-lead-2", pageQuery);
    }

    private static ChangeSummaryProjection changeProjection() {
        ChangeSummaryProjection projection = mock(ChangeSummaryProjection.class);
        when(projection.getId()).thenReturn(UUID.randomUUID());
        when(projection.getChangeKey()).thenReturn("CHG-202605-0001");
        when(projection.getTitle()).thenReturn("Change title");
        when(projection.getStatus()).thenReturn(ChangeStatus.DRAFT);
        when(projection.getRiskLevel()).thenReturn(RiskLevel.HIGH);
        when(projection.getRiskScore()).thenReturn(12);
        when(projection.getChangeLeadId()).thenReturn("change-lead-1");
        when(projection.getCreatedAt()).thenReturn(Instant.parse("2026-05-25T08:00:00Z"));
        when(projection.getActionCount()).thenReturn(2L);
        when(projection.getAttachmentCount()).thenReturn(1L);
        return projection;
    }
}
