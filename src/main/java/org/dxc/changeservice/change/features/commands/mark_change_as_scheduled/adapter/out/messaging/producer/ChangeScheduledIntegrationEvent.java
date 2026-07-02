package org.dxc.changeservice.change.features.commands.mark_change_as_scheduled.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.ChangeScheduledEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.UUID;
/**
 * Integration event payload for change scheduled.
 *
 * @param eventId integration event identifier
 * @param changeId change aggregate identifier
 * @param changeKey change business key
 * @param externalScheduleId external schedule identifier
 * @param occurredOn event occurrence timestamp
 * @author SAADEN Yassin
 */

@Builder
@PublishToOutbox(domainEvent = ChangeScheduledEvent.class, eventType = "CHANGE_SCHEDULED")
public record ChangeScheduledIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        String changeTitle,
        String changeClientCampusId,
        String changeLeadId,
        String externalScheduleId,
        Instant occurredOn
) {
    /**
     * Creates the integration event from the domain event.
     *
     * @param changeScheduledEvent change scheduled event
     * @return predicate built from the filter
     */
    public static ChangeScheduledIntegrationEvent fromDomainEvent(ChangeScheduledEvent changeScheduledEvent) {
        return ChangeScheduledIntegrationEvent.builder()
                .eventId(changeScheduledEvent.getEventId())
                .changeId(UUID.fromString(changeScheduledEvent.getAggregateRootId().toString()))
                .changeKey(changeScheduledEvent.getChangeKey().value())
                .changeTitle(changeScheduledEvent.getChangeTitle().value())
                .changeClientCampusId(changeScheduledEvent.getChangeClientCampusId().value())
                .changeLeadId(changeScheduledEvent.getChangeLeadId().value())
                .externalScheduleId(changeScheduledEvent.getScheduleId())
                .occurredOn(changeScheduledEvent.getOccurredOn())
                .build();
    }
}
