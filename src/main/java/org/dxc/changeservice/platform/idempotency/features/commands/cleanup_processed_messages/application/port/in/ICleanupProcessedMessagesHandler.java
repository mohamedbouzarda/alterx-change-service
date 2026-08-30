package org.dxc.changeservice.platform.idempotency.features.commands.cleanup_processed_messages.application.port.in;

import org.dxc.changeservice.shared.application.ports.in.IVoidCommandHandler;
import org.dxc.changeservice.platform.idempotency.features.commands.cleanup_processed_messages.application.CleanupProcessedMessagesCommand;

/**
 * Application handler for the cleanup processed messages use case.
 *
 */
public interface ICleanupProcessedMessagesHandler extends IVoidCommandHandler<CleanupProcessedMessagesCommand> {
}
