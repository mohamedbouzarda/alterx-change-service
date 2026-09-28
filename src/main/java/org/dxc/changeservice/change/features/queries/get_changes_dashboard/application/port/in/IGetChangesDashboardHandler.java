package org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.port.in;

import org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.GetChangesDashboardQuery;
import org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.dtos.ChangesDashboardResponse;
import org.dxc.changeservice.shared.application.ports.in.IReturnQueryHandler;

/**
 * Inbound port for retrieving the Changes dashboard snapshot.
 */
public interface IGetChangesDashboardHandler
        extends IReturnQueryHandler<ChangesDashboardResponse, GetChangesDashboardQuery> {
}
