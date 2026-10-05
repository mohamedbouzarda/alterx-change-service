package org.dxc.changeservice.change.features.queries.filter_pending_team_lead_decisions.application;

import org.dxc.changeservice.change.features.queries.filter_pending_team_lead_decisions.application.dtos.PendingTeamLeadDecisionResponse;
import org.dxc.changeservice.change.features.queries.filter_pending_team_lead_decisions.application.port.out.IFilterPendingTeamLeadDecisions;
import org.dxc.changeservice.change.features.queries.filter_pending_team_lead_decisions.application.projections.PendingTeamLeadDecisionProjection;
import org.dxc.changeservice.shared.pagination.PageQuery;
import org.dxc.changeservice.shared.pagination.PageResult;
import org.dxc.changeservice.shared.pagination.SortQuery;
import org.dxc.changeservice.shared.pagination.dtos.PageResponse;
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

@DisplayName("Filter pending Team Lead decisions feature")
@ExtendWith(MockitoExtension.class)
class FilterPendingTeamLeadDecisionsHandlerTest {

    @Mock
    private IFilterPendingTeamLeadDecisions port;

    @InjectMocks
    private FilterPendingTeamLeadDecisionsHandler handler;

    @Test
    void given_pending_assignments_when_handled_then_they_are_mapped_for_the_requested_team_lead() {
        PageQuery pageQuery = PageQuery.of(0, 20);
        UUID assignmentId = UUID.randomUUID();
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        Instant assignedAt = Instant.parse("2026-01-01T10:00:00Z");
        PendingTeamLeadDecisionProjection projection = mock(PendingTeamLeadDecisionProjection.class);
        when(projection.getAssignmentId()).thenReturn(assignmentId);
        when(projection.getAssignedAt()).thenReturn(assignedAt);
        when(projection.getChangeId()).thenReturn(changeId);
        when(projection.getChangeKey()).thenReturn("CHG-202601-0001");
        when(projection.getChangeTitle()).thenReturn("Replace gateway");
        when(projection.getActionId()).thenReturn(actionId);
        when(projection.getActionKey()).thenReturn("ACT-0001");
        when(projection.getActionTitle()).thenReturn("Cut over traffic");
        when(port.findPending("team-lead-1", pageQuery)).thenReturn(
                new PageResult<>(List.of(projection), 0, 20, 1, List.of(SortQuery.asc("assignedAt"))));

        PageResponse<PendingTeamLeadDecisionResponse> response =
                handler.handle(new FilterPendingTeamLeadDecisionsQuery("team-lead-1", pageQuery));

        assertThat(response.content()).singleElement().isEqualTo(new PendingTeamLeadDecisionResponse(
                assignmentId, assignedAt, changeId, "CHG-202601-0001", "Replace gateway",
                actionId, "ACT-0001", "Cut over traffic"));
        verify(port).findPending("team-lead-1", pageQuery);
    }

    @Test
    void given_no_pending_assignment_when_handled_then_an_empty_page_is_returned() {
        PageQuery pageQuery = PageQuery.of(0, 20);
        when(port.findPending("team-lead-1", pageQuery)).thenReturn(
                new PageResult<>(List.of(), 0, 20, 0, List.of(SortQuery.asc("assignedAt"))));

        PageResponse<PendingTeamLeadDecisionResponse> response =
                handler.handle(new FilterPendingTeamLeadDecisionsQuery("team-lead-1", pageQuery));

        assertThat(response.content()).isEmpty();
    }
}
