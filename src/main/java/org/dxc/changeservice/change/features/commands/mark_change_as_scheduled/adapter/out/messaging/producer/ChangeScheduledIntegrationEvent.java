package org.dxc.changeservice.change.features.commands.mark_change_as_scheduled.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.ChangeScheduledEvent;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.UUID;
/**
 * Integration event payload for change scheduled.
 *
 * @param eventId integration event identifier
 * @param changeId change aggregate identifier
 * @param changeKey change business key
 * @param externalScheduleId external schedule identifier
 * @param changeTitle change title
 * @param clientCampusId client campus identifier
 * @param ownerCampusId owner campus identifier
 * @param changeLeadId Change Lead identifier
 * @param occurredOn event occurrence timestamp
 */
@Builder
@PublishToOutbox(
        domainEvent = ChangeScheduledEvent.class,
        eventType = "CHANGE_SCHEDULED",
        mapper = ChangeScheduledIntegrationEventMapper.class
)
public record ChangeScheduledIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        String changeTitle,
        String clientCampusId,
        String ownerCampusId,
        String changeLeadId,
        String externalScheduleId,
        Instant occurredOn
) {
}
