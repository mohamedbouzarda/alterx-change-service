package org.dxc.changeservice.change.features.commands.delete_change.application.port.in;

import org.dxc.changeservice.change.features.commands.delete_change.application.DeleteChangeCommand;
import org.dxc.changeservice.seedwork.application.ports.in.IVoidCommandHandler;

/**
 * Application handler for the delete change use case.
 *
 * @author SAADEN Yassin
 */
public interface IDeleteChangeHandler extends IVoidCommandHandler<DeleteChangeCommand> {
}
