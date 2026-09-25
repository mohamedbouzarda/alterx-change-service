package org.dxc.changeservice.change.features.commands.mark_action_as_done.adapter.out.messaging.producer;

import org.dxc.changeservice.change.domain.events.ActionCompletedEvent;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Self-contained notification contract for action completion. */
@PublishToOutbox(
        domainEvent = ActionCompletedEvent.class,
        eventType = "ACTION_COMPLETED",
        mapper = ActionCompletedIntegrationEventMapper.class
)
public record ActionCompletedIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        String changeTitle,
        String clientCampusId,
        String ownerCampusId,
        String changeLeadId,
        UUID actionId,
        String actionKey,
        String actionTitle,
        List<String> teamLeadIds,
        List<String> recipientRoles,
        Instant occurredOn
) {
}
