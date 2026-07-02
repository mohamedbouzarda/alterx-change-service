package org.dxc.changeservice.change.features.commands.mark_action_as_done.adapter.out.messaging.producer;

import org.dxc.changeservice.change.domain.events.ActionCompletedEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Self-contained notification contract for action completion. */
@PublishToOutbox(domainEvent = ActionCompletedEvent.class, eventType = "ACTION_COMPLETED")
public record ActionCompletedIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        String changeTitle,
        String changeClientCampusId,
        String changeLeadId,
        UUID actionId,
        String actionTitle,
        List<String> teamLeadIds,
        List<String> recipientRoles,
        Instant occurredOn
) {
    public static ActionCompletedIntegrationEvent fromDomainEvent(ActionCompletedEvent event) {
        return new ActionCompletedIntegrationEvent(
                event.getEventId(),
                UUID.fromString(event.getAggregateRootId().toString()),
                event.getChangeKey().value(),
                event.getChangeTitle().value(),
                event.getChangeClientCampusId().value(),
                event.getChangeLeadId().value(),
                event.getActionId(),
                event.getActionTitle().value(),
                event.getTeamLeadIds().stream().map(teamLeadId -> teamLeadId.value()).toList(),
                List.of("CHANGE_MANAGER"),
                event.getOccurredOn());
    }
}
