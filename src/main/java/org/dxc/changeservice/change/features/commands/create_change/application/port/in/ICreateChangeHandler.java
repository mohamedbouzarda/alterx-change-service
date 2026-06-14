package org.dxc.changeservice.change.features.commands.create_change.application.port.in;

import org.dxc.changeservice.change.features.commands.create_change.application.CreateChangeCommand;
import org.dxc.changeservice.seedwork.application.ports.in.IReturnCommandHandler;

import java.util.UUID;

/**
 * Application handler for the create change use case.
 *
 * @author SAADEN Yassin
 */
public interface ICreateChangeHandler extends IReturnCommandHandler<UUID, CreateChangeCommand> {}
