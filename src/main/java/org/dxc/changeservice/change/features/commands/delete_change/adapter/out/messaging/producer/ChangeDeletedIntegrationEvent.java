package org.dxc.changeservice.change.features.commands.delete_change.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.ChangeDeletedEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.UUID;

@Builder
@PublishToOutbox(domainEvent = ChangeDeletedEvent.class, eventType = "CHANGE_DELETED")
public record ChangeDeletedIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        String deletedByChangeLeadId,
        Instant occurredOn
) {
    public static ChangeDeletedIntegrationEvent fromDomainEvent(ChangeDeletedEvent event) {
        return ChangeDeletedIntegrationEvent.builder()
                .eventId(event.getEventId())
                .changeId(UUID.fromString(event.getAggregateRootId().toString()))
                .changeKey(event.getKey().value())
                .deletedByChangeLeadId(event.getDeletedByChangeLeadId().value())
                .occurredOn(event.getOccurredOn())
                .build();
    }
}
