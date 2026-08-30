package org.dxc.changeservice.platform.idempotency.features.commands.cleanup_processed_messages.application.port.out;

import java.time.Instant;

/**
 * Feature port for the cleanup processed messages use case.
 *
 */
public interface ICleanupProcessedMessages {
    int cleanupProcessedMessagesBefore(Instant cutoff);
}
