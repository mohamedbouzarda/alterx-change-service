package org.dxc.changeservice.change.features.commands.remove_actions.application.port.in;

import org.dxc.changeservice.change.features.commands.remove_actions.application.RemoveActionsCommand;
import org.dxc.changeservice.shared.application.ports.in.IVoidCommandHandler;

/**
 * Inbound port for removing multiple change actions in bulk.
 */
public interface IRemoveActionsHandler extends IVoidCommandHandler<RemoveActionsCommand> {
}
