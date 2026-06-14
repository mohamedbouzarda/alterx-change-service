package org.dxc.changeservice.idempotency.features.commands.try_mark_as_processed.application;

import org.dxc.changeservice.idempotency.features.commands.try_mark_as_processed.application.port.in.ITryMarkAsProcessedHandler;
import org.dxc.changeservice.idempotency.features.commands.try_mark_as_processed.application.port.out.ITryMarkAsProcessed;

/**
 * Application handler for the try mark as processed use case.
 *
 * @author SAADEN Yassin
 */
public class TryMarkAsProcessedHandler implements ITryMarkAsProcessedHandler {

    private final ITryMarkAsProcessed tryMarkAsProcessed;
    /**
     * Creates a TryMarkAsProcessedHandler instance.
     *
     * @param writeModel write model value
     */

    public TryMarkAsProcessedHandler(ITryMarkAsProcessed writeModel) {
        this.tryMarkAsProcessed = writeModel;
    }
    /**
     * Handles the use-case request.
     *
     * @param command command to handle
     * @return handler result
     */

    @Override
    public Boolean handle(TryMarkAsProcessedCommand command) {
        return tryMarkAsProcessed.tryMarkAsProcessed(command.messageId());
    }
}
