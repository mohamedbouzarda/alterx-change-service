package org.dxc.changeservice.change.features.commands.create_change.application.port.in;

import org.dxc.changeservice.change.features.commands.create_change.application.CreateChangeCommand;
import org.dxc.changeservice.change.features.commands.create_change.application.CreateChangeResult;
import org.dxc.changeservice.shared.application.ports.in.IReturnCommandHandler;

/**
 * Application handler for the create change use case.
 *
 */
public interface ICreateChangeHandler extends IReturnCommandHandler<CreateChangeResult, CreateChangeCommand> {}
