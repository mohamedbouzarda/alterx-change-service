package org.dxc.changeservice.change.features.commands.cancel_change.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.ChangeCancelledEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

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
 * @param occurredOn event occurrence timestamp
 * @author SAADEN Yassin
 */

@Builder
@PublishToOutbox(domainEvent = ChangeCancelledEvent.class, eventType = "CHANGE_CANCELLED")
public record ChangeCancelledIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        String changeClientCampusId,
        String changeTitle,
        String cancelledByChangeLeadId,
        List<String> teamLeadIds,
        Instant occurredOn
) {
    /**
     * Creates the integration event from the domain event.
     *
     * @param changeCancelledEvent change cancelled event
     * @return predicate built from the filter
     */
    public static ChangeCancelledIntegrationEvent fromDomainEvent(ChangeCancelledEvent changeCancelledEvent) {
        return ChangeCancelledIntegrationEvent.builder()
                .eventId(changeCancelledEvent.getEventId())
                .changeId(UUID.fromString(changeCancelledEvent.getAggregateRootId().toString()))
                .changeKey(changeCancelledEvent.getChangeKey().value())
                .changeClientCampusId(changeCancelledEvent.getChangeClientCampusId().value())
                .changeTitle(changeCancelledEvent.getChangeTitle().value())
                .cancelledByChangeLeadId(changeCancelledEvent.getCancelledByUserId().value())
                .teamLeadIds(changeCancelledEvent.getTeamLeadIds().stream()
                        .map(teamLeadId -> teamLeadId.value()).toList())
                .occurredOn(changeCancelledEvent.getOccurredOn())
                .build();
    }
}
