package org.dxc.changeservice.change.features.commands.add_action.application.port.in;

import org.dxc.changeservice.change.features.commands.add_action.application.AddActionCommand;
import org.dxc.changeservice.seedwork.application.ports.in.IReturnCommandHandler;

import java.util.UUID;

/**
 * Application handler for the add action use case.
 *
 * @author SAADEN Yassin
 */
public interface IAddActionHandler extends IReturnCommandHandler<UUID, AddActionCommand> {
}
