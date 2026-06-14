package org.dxc.changeservice.change.features.commands.remove_attachment.application.port.in;

import org.dxc.changeservice.change.features.commands.remove_attachment.application.RemoveAttachmentCommand;
import org.dxc.changeservice.seedwork.application.ports.in.IVoidCommandHandler;

/**
 * Application handler for the remove attachment use case.
 *
 * @author SAADEN Yassin
 */
public interface IRemoveAttachmentHandler extends IVoidCommandHandler<RemoveAttachmentCommand> {
}
