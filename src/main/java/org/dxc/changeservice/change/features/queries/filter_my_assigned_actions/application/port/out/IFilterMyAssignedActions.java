package org.dxc.changeservice.change.features.queries.filter_my_assigned_actions.application.port.out;

import org.dxc.changeservice.change.features.queries.filter_my_assigned_actions.application.projections.MyAssignedActionProjection;
import org.dxc.changeservice.shared.pagination.PageQuery;
import org.dxc.changeservice.shared.pagination.PageResult;

/**
 * Feature port for reading the Actions a Team Lead approved and must execute.
 */
public interface IFilterMyAssignedActions {

    /**
     * Returns the Team Lead current, undecided assignments on Actions under review,
     * oldest assignment first.
     *
     * @param teamLeadId Team Lead identifier
     * @param pageRequest pagination request
     * @return one page of assigned Actions
     */
    PageResult<MyAssignedActionProjection> findAssigned(String teamLeadId, PageQuery pageRequest);
}
