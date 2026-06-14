package org.dxc.changeservice.change.features.commands.add_attachments.application.port.in;

import org.dxc.changeservice.change.features.commands.add_attachments.application.AddAttachmentsCommand;
import org.dxc.changeservice.seedwork.application.ports.in.IReturnCommandHandler;

import java.util.List;
import java.util.UUID;

/**
 * Application handler for the add attachments use case.
 *
 * @author SAADEN Yassin
 */
public interface IAddAttachmentsHandler extends IReturnCommandHandler<List<UUID>, AddAttachmentsCommand> {
}
