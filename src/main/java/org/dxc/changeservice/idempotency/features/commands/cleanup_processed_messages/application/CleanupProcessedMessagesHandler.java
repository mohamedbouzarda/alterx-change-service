package org.dxc.changeservice.idempotency.features.commands.cleanup_processed_messages.application;

import org.dxc.changeservice.idempotency.features.commands.cleanup_processed_messages.application.port.in.ICleanupProcessedMessagesHandler;
import org.dxc.changeservice.idempotency.features.commands.cleanup_processed_messages.application.port.out.ICleanupProcessedMessages;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Application handler for the cleanup processed messages use case.
 *
 * @author SAADEN Yassin
 */
public class CleanupProcessedMessagesHandler implements ICleanupProcessedMessagesHandler {

    ICleanupProcessedMessages cleanupProcessedMessages;
    /**
     * Initializes CleanupProcessedMessagesHandler with its required collaborators.
     *
     * @param cleanupProcessedMessages cleanup processed messages
     */

    public CleanupProcessedMessagesHandler(ICleanupProcessedMessages cleanupProcessedMessages) {
        this.cleanupProcessedMessages = cleanupProcessedMessages;
    }
    /**
     * Executes the application request.
     *
     * @param command command to handle
     */


    @Override
    public void handle(CleanupProcessedMessagesCommand command) {
        int retentionDays = command.retentionDays();
        Instant cutoff = Instant.now().minus(retentionDays, ChronoUnit.DAYS);
        cleanupProcessedMessages.cleanupProcessedMessagesBefore(cutoff);
    }
}
