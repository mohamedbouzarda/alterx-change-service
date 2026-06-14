package org.dxc.changeservice.outbox.features.commands.mark_outbox_event_published.application;

import java.util.UUID;

/**
 * Command payload for the mark outbox event published use case.
 *
 * @param outboxEventId outbox event identifier
 * @author SAADEN Yassin
 *
 */
public record MarkOutboxEventPublishedCommand(
        UUID outboxEventId
) {
}
