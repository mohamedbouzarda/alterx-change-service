package org.dxc.changeservice.change.features.commands.start_change_execution.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.ChangeStartedEvent;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.UUID;
import java.util.List;
/**
 * Integration event payload for change started.
 *
 * @param eventId integration event identifier
 * @param changeId change aggregate identifier
 * @param changeKey change business key
 * @param title title text
 * @param changeLeadId Change Lead identifier
 * @param clientCampusId client campus identifier
 * @param ownerCampusId owner campus identifier
 * @param teamLeadIds assigned Team Lead identifiers
 * @param occurredOn event occurrence timestamp
 */
@Builder
@PublishToOutbox(
        domainEvent = ChangeStartedEvent.class,
        eventType = "CHANGE_EXECUTION_STARTED",
        mapper = ChangeStartedIntegrationEventMapper.class
)
public record ChangeStartedIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        String title,
        String clientCampusId,
        String ownerCampusId,
        String changeLeadId,
        List<String> teamLeadIds,
        Instant occurredOn
) {
}
