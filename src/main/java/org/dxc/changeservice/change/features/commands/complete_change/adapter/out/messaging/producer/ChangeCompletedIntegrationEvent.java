package org.dxc.changeservice.change.features.commands.complete_change.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.ChangeCompletedEvent;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.UUID;
import java.util.List;
/**
 * Integration event payload for change completed.
 *
 * @param eventId integration event identifier
 * @param changeId change aggregate identifier
 * @param changeKey change business key
 * @param title title text
 * @param clientCampusId client campus identifier
 * @param ownerCampusId owner campus identifier
 * @param changeLeadId Change Lead identifier
 * @param teamLeadIds assigned Team Lead identifiers
 * @param recipientRoles notification recipient roles
 * @param occurredOn event occurrence timestamp
 */
@Builder
@PublishToOutbox(
        domainEvent = ChangeCompletedEvent.class,
        eventType = "CHANGE_COMPLETED",
        mapper = ChangeCompletedIntegrationEventMapper.class
)
public record ChangeCompletedIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        String title,
        String clientCampusId,
        String ownerCampusId,
        String changeLeadId,
        List<String> teamLeadIds,
        List<String> recipientRoles,
        Instant occurredOn
) {
}
