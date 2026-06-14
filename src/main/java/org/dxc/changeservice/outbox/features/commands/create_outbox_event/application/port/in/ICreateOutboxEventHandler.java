package org.dxc.changeservice.outbox.features.commands.create_outbox_event.application.port.in;

import org.dxc.changeservice.outbox.features.commands.create_outbox_event.application.CreateOutboxEventCommand;
import org.dxc.changeservice.seedwork.application.ports.in.IReturnCommandHandler;

import java.util.UUID;

/**
 * Application handler for the create outbox event use case.
 *
 * @author SAADEN Yassin
 */
public interface ICreateOutboxEventHandler extends IReturnCommandHandler<UUID, CreateOutboxEventCommand> {
}
