package org.dxc.changeservice.change.features.queries.get_change_by_id.application;

import org.dxc.changeservice.change.features.queries.shared.application.mappers.ChangeProjectionToDto;
import org.dxc.changeservice.change.features.queries.shared.application.ports.out.IChangeDetail;
import org.dxc.changeservice.change.features.queries.shared.application.dtos.ChangeDetailResponse;
import org.dxc.changeservice.change.features.queries.get_change_by_id.application.port.in.IGetChangeByIdHandler;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;

/**
 * Resolves a change detail view by its identifier.
 */
public class GetChangeByIdHandler implements IGetChangeByIdHandler {

    private final IChangeDetail changeDetail;

    public GetChangeByIdHandler(IChangeDetail changeDetail) {
        this.changeDetail = changeDetail;
    }

    @Override
    public ChangeDetailResponse handle(GetChangeByIdQuery query) {
        return changeDetail.findById(query.changeId())
                .map(ChangeProjectionToDto::toDetailResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Change", query.changeId()));
    }
}
