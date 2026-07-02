package org.dxc.changeservice.change.features.commands.update_action.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.ActionReviewReopenedEvent;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Public notification contract for an Action review reopened by an edit. */
@Builder
@PublishToOutbox(
        domainEvent = ActionReviewReopenedEvent.class,
        eventType = "ACTION_REVIEW_REOPENED")
public record ActionReviewReopenedIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        UUID actionId,
        List<String> pendingTeamLeadIds,
        Instant occurredOn
) {
    public static ActionReviewReopenedIntegrationEvent fromDomainEvent(
            ActionReviewReopenedEvent event) {
        return ActionReviewReopenedIntegrationEvent.builder()
                .eventId(event.getEventId())
                .changeId((UUID) event.getAggregateRootId())
                .changeKey(event.getChangeKey().value())
                .actionId(event.getActionId())
                .pendingTeamLeadIds(event.getPendingTeamLeadIds().stream()
                        .map(TeamLeadId::value)
                        .toList())
                .occurredOn(event.getOccurredOn())
                .build();
    }
}
