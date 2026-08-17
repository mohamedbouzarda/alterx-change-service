package org.dxc.changeservice.change.features.queries.get_action_by_id.application;

import org.dxc.changeservice.change.features.queries.get_action_by_id.application.dtos.ActionDetailResponse;
import org.dxc.changeservice.change.features.queries.get_action_by_id.application.mappers.ActionDetailProjectionToDto;
import org.dxc.changeservice.change.features.queries.get_action_by_id.application.port.out.IActionDetailQuery;
import org.dxc.changeservice.change.features.queries.get_action_by_id.application.port.in.IGetActionByIdHandler;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;

/**
 * Application handler for one bounded Action detail read.
 */
public class GetActionByIdHandler implements IGetActionByIdHandler {

    private final IActionDetailQuery actionDetailQuery;

    public GetActionByIdHandler(IActionDetailQuery actionDetailQuery) {
        this.actionDetailQuery = actionDetailQuery;
    }

    @Override
    public ActionDetailResponse handle(GetActionByIdQuery query) {
        return actionDetailQuery.findByIdAndChangeId(query.changeId(), query.actionId())
                .map(ActionDetailProjectionToDto::toDetailResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Action", query.actionId()));
    }
}
