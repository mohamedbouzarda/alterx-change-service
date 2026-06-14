package org.dxc.changeservice.change.features.queries.get_my_changes.application;

import org.dxc.changeservice.change.features.queries.get_my_changes.application.port.in.IGetMyChangesHandler;
import org.dxc.changeservice.change.features.queries.get_my_changes.application.port.out.IGetMyChanges;
import org.dxc.changeservice.change.features.queries.common.dtos.ChangeSummaryResponse;
import org.dxc.changeservice.change.features.queries.common.mappers.ChangeProjectionToDto;
import org.dxc.changeservice.seedwork.query.dtos.PageResponse;

/**
 * Application handler for the get my changes use case.
 *
 * @author SAADEN Yassin
 */
public class GetMyChangesHandler implements IGetMyChangesHandler {

    private final IGetMyChanges getMyChanges;
    /**
     * Creates a GetMyChangesHandler instance.
     *
     * @param myChangesReadModel my changes read model value
     */

    public GetMyChangesHandler(IGetMyChanges myChangesReadModel) {
        this.getMyChanges = myChangesReadModel;
    }
    /**
     * Handles the use-case request.
     *
     * @param query query value
     * @return handler result
     */

    @Override
    public PageResponse<ChangeSummaryResponse> handle(GetMyChangesQuery query) {
        return PageResponse.from(
                getMyChanges.findByChangeLeadId(query.changeLeadId(), query.pageRequest())
                        .map(ChangeProjectionToDto::toSummaryResponse)
        );
    }
}