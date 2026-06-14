package org.dxc.changeservice.idempotency.features.commands.cleanup_processed_messages.application.port.in;

import org.dxc.changeservice.seedwork.application.ports.in.IVoidCommandHandler;
import org.dxc.changeservice.idempotency.features.commands.cleanup_processed_messages.application.CleanupProcessedMessagesCommand;

/**
 * Application handler for the cleanup processed messages use case.
 *
 * @author SAADEN Yassin
 */
public interface ICleanupProcessedMessagesHandler extends IVoidCommandHandler<CleanupProcessedMessagesCommand> {
}
