package org.dxc.changeservice.change.features.commands.add_attachment.application.port.in;

import org.dxc.changeservice.change.features.commands.add_attachment.application.AddAttachmentCommand;
import org.dxc.changeservice.seedwork.application.ports.in.IReturnCommandHandler;

import java.util.UUID;

/**
 * Application handler for the add attachment use case.
 *
 * @author SAADEN Yassin
 */
public interface IAddAttachmentHandler extends IReturnCommandHandler<UUID, AddAttachmentCommand> {
}
