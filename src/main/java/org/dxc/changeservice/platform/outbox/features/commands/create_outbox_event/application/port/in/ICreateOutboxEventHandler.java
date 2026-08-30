package org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.application.port.in;

import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.application.CreateOutboxEventCommand;
import org.dxc.changeservice.shared.application.ports.in.IReturnCommandHandler;

import java.util.UUID;

/**
 * Application handler for the create outbox event use case.
 *
 */
public interface ICreateOutboxEventHandler extends IReturnCommandHandler<UUID, CreateOutboxEventCommand> {
}
