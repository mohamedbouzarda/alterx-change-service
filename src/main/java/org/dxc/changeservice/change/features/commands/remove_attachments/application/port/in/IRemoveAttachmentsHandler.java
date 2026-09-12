package org.dxc.changeservice.change.features.commands.remove_attachments.application.port.in;

import org.dxc.changeservice.change.features.commands.remove_attachments.application.RemoveAttachmentsCommand;
import org.dxc.changeservice.shared.application.ports.in.IVoidCommandHandler;

/**
 * Inbound port for removing multiple change attachments in bulk.
 */
public interface IRemoveAttachmentsHandler extends IVoidCommandHandler<RemoveAttachmentsCommand> {
}
