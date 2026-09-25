package org.dxc.changeservice.change.features.commands.add_action.application.port.in;

import org.dxc.changeservice.change.features.commands.add_action.application.AddActionCommand;
import org.dxc.changeservice.change.features.commands.add_action.application.AddActionResult;
import org.dxc.changeservice.shared.application.ports.in.IReturnCommandHandler;

/**
 * Application handler for the add action use case.
 *
 */
public interface IAddActionHandler extends IReturnCommandHandler<AddActionResult, AddActionCommand> {
}
