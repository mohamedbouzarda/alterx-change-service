package org.dxc.changeservice.change.features.commands.delete_change.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.ChangeDeletedEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.UUID;
/**
 * Kafka integration event payload for change deleted.
 *
 * @param eventId integration event identifier
 * @param changeId change aggregate identifier
 * @param changeKey change business key
 * @param deletedByChangeLeadId Change Lead identifier that deleted the change
 * @param occurredOn event occurrence timestamp
 */

@Builder
@PublishToOutbox(domainEvent = ChangeDeletedEvent.class, eventType = "CHANGE_DELETED")
public record ChangeDeletedIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        String deletedByChangeLeadId,
        Instant occurredOn
) {
    /**
     * Creates the integration event from the domain event.
     *
     * @param event event value
     * @return predicate built from the filter
     */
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
