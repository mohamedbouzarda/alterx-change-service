package org.dxc.changeservice.change.features.queries.get_changes_assigned_to_me.application;

import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.change.features.queries.common.dtos.ChangeSummaryResponse;
import org.dxc.changeservice.change.features.queries.common.projections.ChangeSummaryProjection;
import org.dxc.changeservice.change.features.queries.get_changes_assigned_to_me.application.port.out.IGetChangesAssignedToMe;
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

@DisplayName("Get changes assigned to me feature")
@ExtendWith(MockitoExtension.class)
class GetChangesAssignedToMeHandlerTest {

    @Mock
    private IGetChangesAssignedToMe getChangesAssignedToMe;

    @InjectMocks
    private GetChangesAssignedToMeHandler handler;

    @Test
    void given_team_lead_id_when_handle_then_assigned_changes_are_mapped_to_response_page() {
        PageQuery pageQuery = new PageQuery(0, 10, List.of(SortQuery.desc("createdAt")));
        ChangeSummaryProjection projection = mock(ChangeSummaryProjection.class);
        when(projection.getId()).thenReturn(UUID.randomUUID());
        when(projection.getChangeKey()).thenReturn("CHG-202605-0001");
        when(projection.getTitle()).thenReturn("Assigned change");
        when(projection.getStatus()).thenReturn(ChangeStatus.TEAM_REVIEW);
        when(projection.getRiskLevel()).thenReturn(RiskLevel.MEDIUM);
        when(projection.getRiskScore()).thenReturn(6);
        when(projection.getChangeLeadId()).thenReturn("change-lead-1");
        when(projection.getCreatedAt()).thenReturn(Instant.parse("2026-05-25T08:00:00Z"));
        when(getChangesAssignedToMe.findByAssignedTeamLeadId("team-lead-1", pageQuery))
                .thenReturn(new PageResult<>(List.of(projection), 0, 10, 1, pageQuery.sorts()));

        PageResponse<ChangeSummaryResponse> response =
                handler.handle(new GetChangesAssignedToMeQuery("team-lead-1", pageQuery));

        assertThat(response.content()).hasSize(1);
        assertThat(response.content().getFirst()).hasFieldOrPropertyWithValue("title", "Assigned change");
        assertThat(response.totalPages()).isEqualTo(1);
        assertThat(response.hasNext()).isFalse();
        assertThat(response.sort()).singleElement().satisfies(sort -> {
            assertThat(sort.field()).isEqualTo("createdAt");
            assertThat(sort.direction()).isEqualTo("DESC");
        });
        verify(getChangesAssignedToMe).findByAssignedTeamLeadId("team-lead-1", pageQuery);
    }

    @Test
    void given_team_lead_with_no_assigned_changes_when_handle_then_empty_response_preserves_pagination_metadata() {
        PageQuery pageQuery = new PageQuery(0, 20, List.of(SortQuery.asc("changeKey")));
        when(getChangesAssignedToMe.findByAssignedTeamLeadId("team-lead-2", pageQuery))
                .thenReturn(new PageResult<>(List.of(), 0, 20, 0, pageQuery.sorts()));

        PageResponse<ChangeSummaryResponse> response =
                handler.handle(new GetChangesAssignedToMeQuery("team-lead-2", pageQuery));

        assertThat(response.content()).isEmpty();
        assertThat(response.pageNumber()).isZero();
        assertThat(response.pageSize()).isEqualTo(20);
        assertThat(response.totalElements()).isZero();
        assertThat(response.totalPages()).isZero();
        assertThat(response.hasNext()).isFalse();
        assertThat(response.sort()).singleElement().satisfies(sort -> {
            assertThat(sort.field()).isEqualTo("changeKey");
            assertThat(sort.direction()).isEqualTo("ASC");
        });
        verify(getChangesAssignedToMe).findByAssignedTeamLeadId("team-lead-2", pageQuery);
    }
}
