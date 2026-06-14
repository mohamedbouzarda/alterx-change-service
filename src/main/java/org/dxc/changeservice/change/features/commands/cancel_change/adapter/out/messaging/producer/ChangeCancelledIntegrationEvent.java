package org.dxc.changeservice.change.features.commands.cancel_change.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.ChangeCancelledEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.UUID;

/**
 * Consumed by: Notification Service (tell Change Lead it was cancelled),
 * Audit Service, Schedule Service (cancel any pending scheduling).
 */
@Builder
@PublishToOutbox(domainEvent = ChangeCancelledEvent.class, eventType = "CHANGE_CANCELLED")
/**
 * Outbound adapter supporting the change cancelled integration event feature.
 *
 * @author SAADEN Yassin
 */
public record ChangeCancelledIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        String cancelledByChangeLeadId,
        Instant occurredOn
) {
    public static ChangeCancelledIntegrationEvent fromDomainEvent(ChangeCancelledEvent changeCancelledEvent) {
        return ChangeCancelledIntegrationEvent.builder()
                .eventId(changeCancelledEvent.getEventId())
                .changeId(UUID.fromString(changeCancelledEvent.getAggregateRootId().toString()))
                .changeKey(changeCancelledEvent.getChangeKey().value())
                .cancelledByChangeLeadId(changeCancelledEvent.getCancelledByUserId().value())
                .occurredOn(changeCancelledEvent.getOccurredOn())
                .build();
    }
}
