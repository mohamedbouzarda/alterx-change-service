package org.dxc.changeservice.change.features.commands.submit_action_after_rework.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.ActionSubmittedAfterReworkEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Integration event consumed to notify reviewers about an Action submitted after rework.
 */
@Builder
@PublishToOutbox(
        domainEvent = ActionSubmittedAfterReworkEvent.class,
        eventType = "ACTION_SUBMITTED_AFTER_REWORK")
public record ActionSubmittedAfterReworkIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        UUID actionId,
        List<String> pendingTeamLeadIds,
        Instant occurredOn
) {
    public static ActionSubmittedAfterReworkIntegrationEvent fromDomainEvent(
            ActionSubmittedAfterReworkEvent event) {
        return ActionSubmittedAfterReworkIntegrationEvent.builder()
                .eventId(event.getEventId())
                .changeId((UUID) event.getAggregateRootId())
                .changeKey(event.getChangeKey().value())
                .actionId(event.getActionId())
                .pendingTeamLeadIds(event.getPendingTeamLeadIds().stream()
                        .map(teamLeadId -> teamLeadId.value())
                        .toList())
                .occurredOn(event.getOccurredOn())
                .build();
    }
}
