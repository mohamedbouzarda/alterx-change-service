package org.dxc.changeservice.change.features.queries.get_change_by_key.application;

import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.features.queries.shared.application.mappers.ChangeProjectionToDto;
import org.dxc.changeservice.change.features.queries.shared.application.ports.out.IChangeDetailQuery;
import org.dxc.changeservice.change.features.queries.shared.application.dtos.ChangeDetailResponse;
import org.dxc.changeservice.change.features.queries.get_change_by_key.application.port.in.IGetChangeByKeyHandler;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;

/**
 * Resolves a change detail view by its business key.
 */
public class GetChangeByKeyHandler implements IGetChangeByKeyHandler {

    private final IChangeDetailQuery changeDetailQuery;

    public GetChangeByKeyHandler(IChangeDetailQuery changeDetailQuery) {
        this.changeDetailQuery = changeDetailQuery;
    }

    @Override
    public ChangeDetailResponse handle(GetChangeByKeyQuery query) {
        ChangeKey key = ChangeKey.of(query.key());
        return changeDetailQuery.findByKey(key.value())
                .map(ChangeProjectionToDto::toDetailResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Change", query.key()));
    }
}
