package org.dxc.changeservice.change.features.commands.restore_change.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.ChangeRestoredEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.UUID;
/**
 * Kafka integration event payload for change restored.
 *
 * @param eventId integration event identifier
 * @param changeId change aggregate identifier
 * @param changeKey change business key
 * @param restoredByChangeLeadId Change Lead identifier that restored the change
 * @param occurredOn event occurrence timestamp
 */

@Builder
@PublishToOutbox(domainEvent = ChangeRestoredEvent.class, eventType = "CHANGE_RESTORED")
public record ChangeRestoredIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        String restoredByChangeLeadId,
        Instant occurredOn
) {
    /**
     * Creates the integration event from the domain event.
     *
     * @param event event value
     * @return predicate built from the filter
     */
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
