package org.dxc.changeservice.platform.idempotency.features.commands.try_mark_as_processed.application.port.in;

import org.dxc.changeservice.shared.application.ports.in.IReturnCommandHandler;
import org.dxc.changeservice.platform.idempotency.features.commands.try_mark_as_processed.application.TryMarkAsProcessedCommand;

/**
 * Application handler for the try mark as processed use case.
 *
 */
public interface ITryMarkAsProcessedHandler extends IReturnCommandHandler<Boolean, TryMarkAsProcessedCommand> {
}
