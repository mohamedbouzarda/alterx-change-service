package org.dxc.changeservice.change.features.commands.mark_change_as_scheduled.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.ChangeScheduledEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.UUID;

/**
 * Consumed by: Notification Service (confirm scheduling to Change Lead and team leads).
 */
@Builder
@PublishToOutbox(domainEvent = ChangeScheduledEvent.class, eventType = "CHANGE_SCHEDULED")
/**
 * Outbound adapter supporting the change scheduled integration event feature.
 *
 * @author SAADEN Yassin
 */
public record ChangeScheduledIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        String externalScheduleId,
        Instant occurredOn
) {
    public static ChangeScheduledIntegrationEvent fromDomainEvent(ChangeScheduledEvent changeScheduledEvent) {
        return ChangeScheduledIntegrationEvent.builder()
                .eventId(changeScheduledEvent.getEventId())
                .changeId(UUID.fromString(changeScheduledEvent.getAggregateRootId().toString()))
                .changeKey(changeScheduledEvent.getChangeKey().value())
                .externalScheduleId(changeScheduledEvent.getScheduleId())
                .occurredOn(changeScheduledEvent.getOccurredOn())
                .build();
    }
}
