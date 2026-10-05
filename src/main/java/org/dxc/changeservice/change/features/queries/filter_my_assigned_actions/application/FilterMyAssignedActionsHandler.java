package org.dxc.changeservice.change.features.queries.filter_my_assigned_actions.application;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.features.queries.filter_my_assigned_actions.application.dtos.MyAssignedActionResponse;
import org.dxc.changeservice.change.features.queries.filter_my_assigned_actions.application.port.in.IFilterMyAssignedActionsHandler;
import org.dxc.changeservice.change.features.queries.filter_my_assigned_actions.application.port.out.IFilterMyAssignedActions;
import org.dxc.changeservice.change.features.queries.filter_my_assigned_actions.application.projections.MyAssignedActionProjection;
import org.dxc.changeservice.shared.pagination.dtos.PageResponse;

/**
 * Lists the Actions the calling Team Lead is responsible for executing.
 *
 * <p>Reuses the existing assignment model instead of introducing a new one: the Team Lead that
 * approved an Action's current revision is its executing owner (the same rule
 * {@code MarkActionAsDone} enforces), so the Actions to execute are the caller's own approved,
 * non-superseded assignments whose Action is ready for, in, or past execution. Whether an Action
 * can be completed right now mirrors the domain guard: both the Action and its Change must be
 * {@code IN_PROGRESS}.</p>
 */
public class FilterMyAssignedActionsHandler implements IFilterMyAssignedActionsHandler {

    private final IFilterMyAssignedActions filterMyAssignedActions;

    public FilterMyAssignedActionsHandler(IFilterMyAssignedActions filterMyAssignedActions) {
        this.filterMyAssignedActions = filterMyAssignedActions;
    }

    @Override
    public PageResponse<MyAssignedActionResponse> handle(FilterMyAssignedActionsQuery query) {
        return PageResponse.from(
                filterMyAssignedActions.findAssigned(query.teamLeadId(), query.pageRequest())
                        .map(FilterMyAssignedActionsHandler::toResponse));
    }

    private static MyAssignedActionResponse toResponse(MyAssignedActionProjection projection) {
        boolean completable = projection.getActionStatus() == ActionStatus.IN_PROGRESS
                && projection.getChangeStatus() == ChangeStatus.IN_PROGRESS;
        return new MyAssignedActionResponse(
                projection.getAssignmentId(),
                projection.getAssignedAt(),
                projection.getChangeId(),
                projection.getChangeKey(),
                projection.getChangeTitle(),
                projection.getChangeStatus().name(),
                projection.getRiskLevel() == null ? null : projection.getRiskLevel().name(),
                projection.getActionId(),
                projection.getActionKey(),
                projection.getActionTitle(),
                projection.getActionStatus().name(),
                completable);
    }
}
