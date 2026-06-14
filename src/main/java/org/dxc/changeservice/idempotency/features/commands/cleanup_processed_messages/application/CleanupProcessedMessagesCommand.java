package org.dxc.changeservice.idempotency.features.commands.cleanup_processed_messages.application;

/**
 * Command payload for the cleanup processed messages use case.
 *
 * @param retentionDays retention period in days
 * @author SAADEN Yassin
 *
 */
public record CleanupProcessedMessagesCommand(
        int retentionDays
) {
}
