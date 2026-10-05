package org.dxc.changeservice.change.features.queries.filter_my_assigned_actions.application;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.change.features.queries.filter_my_assigned_actions.application.dtos.MyAssignedActionResponse;
import org.dxc.changeservice.change.features.queries.filter_my_assigned_actions.application.port.out.IFilterMyAssignedActions;
import org.dxc.changeservice.change.features.queries.filter_my_assigned_actions.application.projections.MyAssignedActionProjection;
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

@DisplayName("Filter my assigned Actions feature")
@ExtendWith(MockitoExtension.class)
class FilterMyAssignedActionsHandlerTest {

    private static final PageQuery PAGE = PageQuery.of(0, 20);

    @Mock
    private IFilterMyAssignedActions port;

    @InjectMocks
    private FilterMyAssignedActionsHandler handler;

    private MyAssignedActionProjection projection(ActionStatus actionStatus, ChangeStatus changeStatus, RiskLevel risk) {
        MyAssignedActionProjection projection = mock(MyAssignedActionProjection.class);
        when(projection.getAssignmentId()).thenReturn(UUID.fromString("00000000-0000-0000-0000-000000000001"));
        when(projection.getAssignedAt()).thenReturn(Instant.parse("2026-01-01T10:00:00Z"));
        when(projection.getChangeId()).thenReturn(UUID.fromString("00000000-0000-0000-0000-000000000002"));
        when(projection.getChangeKey()).thenReturn("CHG-202601-0001");
        when(projection.getChangeTitle()).thenReturn("Replace gateway");
        when(projection.getChangeStatus()).thenReturn(changeStatus);
        when(projection.getRiskLevel()).thenReturn(risk);
        when(projection.getActionId()).thenReturn(UUID.fromString("00000000-0000-0000-0000-000000000003"));
        when(projection.getActionKey()).thenReturn("ACT-0001");
        when(projection.getActionTitle()).thenReturn("Cut over traffic");
        when(projection.getActionStatus()).thenReturn(actionStatus);
        return projection;
    }

    private PageResponse<MyAssignedActionResponse> handle(MyAssignedActionProjection projection) {
        when(port.findAssigned("team-lead-1", PAGE)).thenReturn(
                new PageResult<>(List.of(projection), 0, 20, 1, List.of(SortQuery.asc("assignedAt"))));
        return handler.handle(new FilterMyAssignedActionsQuery("team-lead-1", PAGE));
    }

    @Test
    void given_an_action_in_progress_of_a_change_in_progress_when_handled_then_it_is_completable() {
        PageResponse<MyAssignedActionResponse> response =
                handle(projection(ActionStatus.IN_PROGRESS, ChangeStatus.IN_PROGRESS, RiskLevel.HIGH));

        assertThat(response.content()).singleElement().isEqualTo(new MyAssignedActionResponse(
                UUID.fromString("00000000-0000-0000-0000-000000000001"),
                Instant.parse("2026-01-01T10:00:00Z"),
                UUID.fromString("00000000-0000-0000-0000-000000000002"),
                "CHG-202601-0001", "Replace gateway", "IN_PROGRESS", "HIGH",
                UUID.fromString("00000000-0000-0000-0000-000000000003"),
                "ACT-0001", "Cut over traffic", "IN_PROGRESS", true));
        verify(port).findAssigned("team-lead-1", PAGE);
    }

    @Test
    void given_an_action_not_yet_released_for_execution_when_handled_then_it_is_not_completable() {
        PageResponse<MyAssignedActionResponse> response = handle(
                projection(ActionStatus.READY_FOR_EXECUTION, ChangeStatus.READY_FOR_IMPLEMENTATION, RiskLevel.LOW));

        assertThat(response.content()).singleElement().extracting(MyAssignedActionResponse::completable)
                .isEqualTo(false);
    }

    @Test
    void given_an_action_already_done_when_handled_then_it_is_not_completable() {
        PageResponse<MyAssignedActionResponse> response =
                handle(projection(ActionStatus.DONE, ChangeStatus.IN_PROGRESS, null));

        assertThat(response.content()).singleElement().satisfies(item -> {
            assertThat(item.completable()).isFalse();
            assertThat(item.riskLevel()).isNull();
        });
    }

    @Test
    void given_no_assigned_action_when_handled_then_an_empty_page_is_returned() {
        when(port.findAssigned("team-lead-1", PAGE)).thenReturn(
                new PageResult<>(List.of(), 0, 20, 0, List.of(SortQuery.asc("assignedAt"))));

        assertThat(handler.handle(new FilterMyAssignedActionsQuery("team-lead-1", PAGE)).content()).isEmpty();
    }
}
