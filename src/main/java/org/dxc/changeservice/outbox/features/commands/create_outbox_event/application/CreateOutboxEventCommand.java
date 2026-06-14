package org.dxc.changeservice.outbox.features.commands.create_outbox_event.application;

import java.time.Instant;
import java.util.UUID;

/**
 * Command payload for the create outbox event use case.
 *
 * @author SAADEN Yassin
 */
public record CreateOutboxEventCommand(
        UUID id,
        String eventType,
        Object aggregateId,
        String payload,
        Instant occurredOn
) {
}
