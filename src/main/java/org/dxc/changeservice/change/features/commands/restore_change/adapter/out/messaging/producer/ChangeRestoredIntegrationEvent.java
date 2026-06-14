package org.dxc.changeservice.change.features.commands.restore_change.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.ChangeRestoredEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.UUID;

@Builder
@PublishToOutbox(domainEvent = ChangeRestoredEvent.class, eventType = "CHANGE_RESTORED")
public record ChangeRestoredIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        String restoredByChangeLeadId,
        Instant occurredOn
) {
    public static ChangeRestoredIntegrationEvent fromDomainEvent(ChangeRestoredEvent event) {
        return ChangeRestoredIntegrationEvent.builder()
                .eventId(event.getEventId())
                .changeId(UUID.fromString(event.getAggregateRootId().toString()))
                .changeKey(event.getKey().value())
                .restoredByChangeLeadId(event.getRestoredByChangeLeadId().value())
                .occurredOn(event.getOccurredOn())
                .build();
    }
}
