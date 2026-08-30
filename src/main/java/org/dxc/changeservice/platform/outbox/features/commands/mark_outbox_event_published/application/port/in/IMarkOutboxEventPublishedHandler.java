package org.dxc.changeservice.platform.outbox.features.commands.mark_outbox_event_published.application.port.in;

import org.dxc.changeservice.platform.outbox.features.commands.mark_outbox_event_published.application.MarkOutboxEventPublishedCommand;
import org.dxc.changeservice.shared.application.ports.in.IVoidCommandHandler;

/**
 * Application handler for the mark outbox event published use case.
 *
 */
public interface IMarkOutboxEventPublishedHandler extends IVoidCommandHandler<MarkOutboxEventPublishedCommand> {
}
