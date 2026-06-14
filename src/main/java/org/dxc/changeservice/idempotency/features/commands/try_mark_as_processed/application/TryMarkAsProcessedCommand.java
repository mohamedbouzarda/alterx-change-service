package org.dxc.changeservice.idempotency.features.commands.try_mark_as_processed.application;

/**
 * Command payload for the try mark as processed use case.
 *
 * @author SAADEN Yassin
 */
public record TryMarkAsProcessedCommand(
        String messageId
) {
}
