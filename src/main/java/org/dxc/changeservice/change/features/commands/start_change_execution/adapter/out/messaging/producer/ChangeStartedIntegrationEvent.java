package org.dxc.changeservice.change.features.commands.start_change_execution.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.ChangeStartedEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.UUID;

/**
 * Consumed by: Notification Service (tell team leads they have pending work to be assigned).
 */
@Builder
@PublishToOutbox(domainEvent = ChangeStartedEvent.class, eventType = "CHANGE_EXECUTION_STARTED")
/**
 * Outbound adapter supporting the change started integration event feature.
 *
 * @author SAADEN Yassin
 */
public record ChangeStartedIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        String title,
        String changeLeadId,
        Instant occurredOn
) {
    public static ChangeStartedIntegrationEvent fromDomainEvent(ChangeStartedEvent changeStartedEvent) {
        return ChangeStartedIntegrationEvent.builder()
                .eventId(changeStartedEvent.getEventId())
                .changeId(UUID.fromString(changeStartedEvent.getAggregateRootId().toString()))
                .changeKey(changeStartedEvent.getChangeKey().value())
                .title(changeStartedEvent.getTitle().value())
                .changeLeadId(changeStartedEvent.getChangeLeadId().value())
                .occurredOn(changeStartedEvent.getOccurredOn())
                .build();
    }
}
