package org.dxc.changeservice.outbox.features.commands.mark_outbox_event_published.application.port.in;

import org.dxc.changeservice.outbox.features.commands.mark_outbox_event_published.application.MarkOutboxEventPublishedCommand;
import org.dxc.changeservice.seedwork.application.ports.in.IVoidCommandHandler;

/**
 * Application handler for the mark outbox event published use case.
 *
 * @author SAADEN Yassin
 */
public interface IMarkOutboxEventPublishedHandler extends IVoidCommandHandler<MarkOutboxEventPublishedCommand> {
}
