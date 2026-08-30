package org.dxc.changeservice.change.features.commands.cancel_change.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.ChangeCancelledEvent;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.UUID;
import java.util.List;
/**
 * Integration event payload for change cancelled.
 *
 * @param eventId integration event identifier
 * @param changeId change aggregate identifier
 * @param changeKey change business key
 * @param cancelledByChangeLeadId Change Lead identifier that cancelled the change
 * @param changeTitle change title
 * @param clientCampusId client campus identifier
 * @param ownerCampusId owner campus identifier
 * @param teamLeadIds assigned Team Lead identifiers
 * @param occurredOn event occurrence timestamp
 */
@Builder
@PublishToOutbox(
        domainEvent = ChangeCancelledEvent.class,
        eventType = "CHANGE_CANCELLED",
        mapper = ChangeCancelledIntegrationEventMapper.class
)
public record ChangeCancelledIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        String clientCampusId,
        String ownerCampusId,
        String changeTitle,
        String cancelledByChangeLeadId,
        List<String> teamLeadIds,
        Instant occurredOn
) {
}
