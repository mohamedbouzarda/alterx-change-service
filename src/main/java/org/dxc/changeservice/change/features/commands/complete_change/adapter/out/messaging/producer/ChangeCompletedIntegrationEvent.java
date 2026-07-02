package org.dxc.changeservice.change.features.commands.complete_change.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.ChangeCompletedEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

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
 * @param occurredOn event occurrence timestamp
 * @author SAADEN Yassin
 */

@Builder
@PublishToOutbox(domainEvent = ChangeCompletedEvent.class, eventType = "CHANGE_COMPLETED")
public record ChangeCompletedIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        String title,
        String changeClientCampusId,
        String changeLeadId,
        List<String> teamLeadIds,
        List<String> recipientRoles,
        Instant occurredOn
) {
    /**
     * Creates the integration event from the domain event.
     *
     * @param changeCompletedEvent change completed event
     * @return predicate built from the filter
     */
    public static ChangeCompletedIntegrationEvent fromDomainEvent(ChangeCompletedEvent changeCompletedEvent) {
        return ChangeCompletedIntegrationEvent.builder()
                .eventId(changeCompletedEvent.getEventId())
                .changeId(UUID.fromString(changeCompletedEvent.getAggregateRootId().toString()))
                .changeKey(changeCompletedEvent.getChangeKey().value())
                .title(changeCompletedEvent.getTitle().value())
                .changeClientCampusId(changeCompletedEvent.getChangeClientCampusId().value())
                .changeLeadId(changeCompletedEvent.getChangeLeadId().value())
                .teamLeadIds(changeCompletedEvent.getTeamLeadIds().stream()
                        .map(teamLeadId -> teamLeadId.value()).toList())
                .recipientRoles(List.of("CHANGE_MANAGER", "OUTSOURCING_MANAGER"))
                .occurredOn(changeCompletedEvent.getOccurredOn())
                .build();
    }
}
