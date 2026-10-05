package org.dxc.changeservice.change.features.queries.filter_my_assigned_actions.application.port.in;

import org.dxc.changeservice.change.features.queries.filter_my_assigned_actions.application.FilterMyAssignedActionsQuery;
import org.dxc.changeservice.change.features.queries.filter_my_assigned_actions.application.dtos.MyAssignedActionResponse;
import org.dxc.changeservice.shared.application.ports.in.IReturnQueryHandler;
import org.dxc.changeservice.shared.pagination.dtos.PageResponse;

/**
 * Application handler for the my assigned Actions use case.
 */
public interface IFilterMyAssignedActionsHandler
        extends IReturnQueryHandler<PageResponse<MyAssignedActionResponse>, FilterMyAssignedActionsQuery> {
}
