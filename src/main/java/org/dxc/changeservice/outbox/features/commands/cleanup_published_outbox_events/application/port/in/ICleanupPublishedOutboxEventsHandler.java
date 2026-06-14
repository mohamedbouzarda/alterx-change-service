package org.dxc.changeservice.outbox.features.commands.cleanup_published_outbox_events.application.port.in;

import org.dxc.changeservice.seedwork.application.ports.in.IVoidCommandHandler;
import org.dxc.changeservice.outbox.features.commands.cleanup_published_outbox_events.application.CleanupPublishedOutboxEventsCommand;

/**
 * Application handler for the cleanup published outbox events use case.
 *
 * @author SAADEN Yassin
 */
public interface ICleanupPublishedOutboxEventsHandler extends IVoidCommandHandler<CleanupPublishedOutboxEventsCommand> {
}
