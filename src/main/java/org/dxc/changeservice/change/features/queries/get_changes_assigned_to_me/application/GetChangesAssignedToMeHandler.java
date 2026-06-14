package org.dxc.changeservice.change.features.queries.get_changes_assigned_to_me.application;

import org.dxc.changeservice.change.features.queries.get_changes_assigned_to_me.application.port.in.IGetChangesAssignedToMeHandler;
import org.dxc.changeservice.change.features.queries.get_changes_assigned_to_me.application.port.out.IGetChangesAssignedToMe;
import org.dxc.changeservice.change.features.queries.common.dtos.ChangeSummaryResponse;
import org.dxc.changeservice.change.features.queries.common.mappers.ChangeProjectionToDto;
import org.dxc.changeservice.seedwork.query.dtos.PageResponse;

/**
 * Application handler for the get changes assigned to me use case.
 *
 * @author SAADEN Yassin
 */
public class GetChangesAssignedToMeHandler implements IGetChangesAssignedToMeHandler {

    private final IGetChangesAssignedToMe getChangesAssignedToMe;
    /**
     * Creates a GetChangesAssignedToMeHandler instance.
     *
     * @param assignedToMeReadModel assigned to me read model value
     */

    public GetChangesAssignedToMeHandler(IGetChangesAssignedToMe assignedToMeReadModel) {
        this.getChangesAssignedToMe = assignedToMeReadModel;
    }
    /**
     * Handles the use-case request.
     *
     * @param query query value
     * @return handler result
     */

    @Override
    public PageResponse<ChangeSummaryResponse> handle(GetChangesAssignedToMeQuery query) {
        return PageResponse.from(
                getChangesAssignedToMe.findByAssignedTeamLeadId(query.teamLeadId(), query.pageRequest())
                        .map(ChangeProjectionToDto::toSummaryResponse)
        );
    }
}