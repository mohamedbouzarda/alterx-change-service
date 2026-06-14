package org.dxc.changeservice.change.features.commands.add_actions.application.port.in;

import org.dxc.changeservice.change.features.commands.add_actions.application.AddActionsCommand;
import org.dxc.changeservice.seedwork.application.ports.in.IReturnCommandHandler;

import java.util.List;
import java.util.UUID;

/**
 * Application handler for the add actions use case.
 *
 * @author SAADEN Yassin
 */
public interface IAddActionsHandler extends IReturnCommandHandler<List<UUID>, AddActionsCommand> {
}
