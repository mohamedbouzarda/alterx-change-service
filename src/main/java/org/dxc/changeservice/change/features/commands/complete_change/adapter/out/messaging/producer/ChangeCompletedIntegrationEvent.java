package org.dxc.changeservice.change.features.commands.complete_change.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.ChangeCompletedEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.UUID;

/**
 * Consumed by: Audit Service, Notification Service, Reporting dashboards.
 */
@Builder
@PublishToOutbox(domainEvent = ChangeCompletedEvent.class, eventType = "CHANGE_COMPLETED")
/**
 * Outbound adapter supporting the change completed integration event feature.
 *
 * @author SAADEN Yassin
 */
public record ChangeCompletedIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        String title,
        Instant occurredOn
) {
    public static ChangeCompletedIntegrationEvent fromDomainEvent(ChangeCompletedEvent changeCompletedEvent) {
        return ChangeCompletedIntegrationEvent.builder()
                .eventId(changeCompletedEvent.getEventId())
                .changeId(UUID.fromString(changeCompletedEvent.getAggregateRootId().toString()))
                .changeKey(changeCompletedEvent.getChangeKey().value())
                .title(changeCompletedEvent.getTitle().value())
                .occurredOn(changeCompletedEvent.getOccurredOn())
                .build();
    }
}
