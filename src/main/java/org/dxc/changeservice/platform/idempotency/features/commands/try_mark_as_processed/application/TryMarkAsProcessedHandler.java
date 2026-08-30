package org.dxc.changeservice.platform.idempotency.features.commands.try_mark_as_processed.application;

import org.dxc.changeservice.platform.idempotency.features.commands.try_mark_as_processed.application.port.in.ITryMarkAsProcessedHandler;
import org.dxc.changeservice.platform.idempotency.features.commands.try_mark_as_processed.application.port.out.ITryMarkAsProcessed;

/**
 * Application handler for the try mark as processed use case.
 *
 */
public class TryMarkAsProcessedHandler implements ITryMarkAsProcessedHandler {

    private final ITryMarkAsProcessed tryMarkAsProcessed;

    public TryMarkAsProcessedHandler(ITryMarkAsProcessed writeModel) {
        this.tryMarkAsProcessed = writeModel;
    }
    /**
     * Executes the application request.
     *
     * @param command command to handle
     * @return handler result
     */
    @Override
    public Boolean handle(TryMarkAsProcessedCommand command) {
        return tryMarkAsProcessed.tryMarkAsProcessed(command.messageId());
    }
}
