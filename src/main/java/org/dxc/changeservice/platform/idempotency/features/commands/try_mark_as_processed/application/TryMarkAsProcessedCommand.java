package org.dxc.changeservice.platform.idempotency.features.commands.try_mark_as_processed.application;

/**
 * Command payload for the try mark as processed use case.
 *
 * @param messageId message identifier used for idempotency
 *
 */
public record TryMarkAsProcessedCommand(
        String messageId
) {
}
