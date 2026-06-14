package org.dxc.changeservice.idempotency.features.commands.cleanup_processed_messages.application.port.out;

import java.time.Instant;

/**
 * Feature port for the cleanup processed messages use case.
 *
 * @author SAADEN Yassin
 */
public interface ICleanupProcessedMessages {
    int cleanupProcessedMessagesBefore(Instant cutoff);
}
