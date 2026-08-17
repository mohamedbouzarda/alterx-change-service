package org.dxc.changeservice.change.features.commands.update_change.application.port.in;

import org.dxc.changeservice.change.features.commands.update_change.application.UpdateChangeCommand;
import org.dxc.changeservice.seedwork.application.ports.in.IVoidCommandHandler;

/**
 * Application handler for the update change use case.
 *
 */
public interface IUpdateChangeHandler extends IVoidCommandHandler<UpdateChangeCommand> {
}
