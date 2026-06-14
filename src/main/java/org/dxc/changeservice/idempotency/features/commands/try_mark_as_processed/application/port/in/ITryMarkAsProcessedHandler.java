package org.dxc.changeservice.idempotency.features.commands.try_mark_as_processed.application.port.in;

import org.dxc.changeservice.seedwork.application.ports.in.IReturnCommandHandler;
import org.dxc.changeservice.idempotency.features.commands.try_mark_as_processed.application.TryMarkAsProcessedCommand;

/**
 * Application handler for the try mark as processed use case.
 *
 * @author SAADEN Yassin
 */
public interface ITryMarkAsProcessedHandler extends IReturnCommandHandler<Boolean, TryMarkAsProcessedCommand> {
}
