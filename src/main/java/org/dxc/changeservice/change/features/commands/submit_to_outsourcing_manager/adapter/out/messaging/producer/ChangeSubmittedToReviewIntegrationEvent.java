package org.dxc.changeservice.change.features.commands.submit_to_outsourcing_manager.adapter.out.messaging.producer;

import org.dxc.changeservice.change.domain.events.ChangeSubmittedToReviewEvent;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.UUID;
/**
 * Integration event payload for change submitted to review.
 *
 * @param eventId integration event identifier
 * @param changeId change aggregate identifier
 * @param occurredOn event occurrence timestamp
 */
@PublishToOutbox(
        domainEvent = ChangeSubmittedToReviewEvent.class,
        eventType = "CHANGE_SUBMITTED_FOR_OUTSOURCING_REVIEW",
        mapper = ChangeSubmittedToReviewIntegrationEventMapper.class
)
public record ChangeSubmittedToReviewIntegrationEvent(
        UUID eventId,
        UUID changeId,
        Instant occurredOn
) {
}
