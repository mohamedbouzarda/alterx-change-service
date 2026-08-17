package org.dxc.changeservice.change.features.queries.get_change_by_id.application;

import org.dxc.changeservice.change.features.queries.common.mappers.ChangeProjectionToDto;
import org.dxc.changeservice.change.features.queries.common.ports.out.IChangeDetailQuery;
import org.dxc.changeservice.change.features.queries.common.dtos.ChangeDetailResponse;
import org.dxc.changeservice.change.features.queries.get_change_by_id.application.port.in.IGetChangeByIdHandler;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;

/**
 * Resolves a change detail view by its identifier.
 */
public class GetChangeByIdHandler implements IGetChangeByIdHandler {

    private final IChangeDetailQuery changeDetailQuery;

    public GetChangeByIdHandler(IChangeDetailQuery changeDetailQuery) {
        this.changeDetailQuery = changeDetailQuery;
    }

    @Override
    public ChangeDetailResponse handle(GetChangeByIdQuery query) {
        return changeDetailQuery.findById(query.changeId())
                .map(ChangeProjectionToDto::toDetailResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Change", query.changeId()));
    }
}
