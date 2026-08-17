package org.dxc.changeservice.change.features.queries.check_change_existence.application.port.in;

import org.dxc.changeservice.change.features.queries.check_change_existence.application.CheckChangeExistenceQuery;
import org.dxc.changeservice.seedwork.application.ports.in.IVoidQueryHandler;

/**
 * Application boundary for a lightweight Change existence check.
 */
public interface ICheckChangeExistenceHandler extends IVoidQueryHandler<CheckChangeExistenceQuery> {
}
