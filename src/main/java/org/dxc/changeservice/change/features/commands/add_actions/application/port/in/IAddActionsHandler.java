package org.dxc.changeservice.change.features.commands.add_actions.application.port.in;

import org.dxc.changeservice.change.features.commands.add_actions.application.AddActionsCommand;
import org.dxc.changeservice.change.features.commands.add_actions.application.AddActionsResult;
import org.dxc.changeservice.shared.application.ports.in.IReturnCommandHandler;

/**
 * Application handler for the add actions use case.
 *
 */
public interface IAddActionsHandler extends IReturnCommandHandler<AddActionsResult, AddActionsCommand> {
}
