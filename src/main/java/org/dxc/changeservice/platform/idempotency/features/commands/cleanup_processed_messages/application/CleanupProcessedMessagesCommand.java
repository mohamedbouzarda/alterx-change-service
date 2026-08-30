package org.dxc.changeservice.platform.idempotency.features.commands.cleanup_processed_messages.application;

/**
 * Command payload for the cleanup processed messages use case.
 *
 * @param retentionDays retention period in days
 *
 */
public record CleanupProcessedMessagesCommand(
        int retentionDays
) {
}
