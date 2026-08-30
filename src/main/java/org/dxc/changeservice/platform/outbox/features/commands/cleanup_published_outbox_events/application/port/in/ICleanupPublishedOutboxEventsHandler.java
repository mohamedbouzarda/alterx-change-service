package org.dxc.changeservice.platform.outbox.features.commands.cleanup_published_outbox_events.application.port.in;

import org.dxc.changeservice.shared.application.ports.in.IVoidCommandHandler;
import org.dxc.changeservice.platform.outbox.features.commands.cleanup_published_outbox_events.application.CleanupPublishedOutboxEventsCommand;

/**
 * Application handler for the cleanup published outbox events use case.
 *
 */
public interface ICleanupPublishedOutboxEventsHandler extends IVoidCommandHandler<CleanupPublishedOutboxEventsCommand> {
}
