package org.dxc.changeservice.change.features.commands.start_change_execution.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.ChangeStartedEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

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
 * @param occurredOn event occurrence timestamp
 * @author SAADEN Yassin
 */

@Builder
@PublishToOutbox(domainEvent = ChangeStartedEvent.class, eventType = "CHANGE_EXECUTION_STARTED")
public record ChangeStartedIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        String title,
        String changeClientCampusId,
        String changeLeadId,
        List<String> teamLeadIds,
        Instant occurredOn
) {
    /**
     * Creates the integration event from the domain event.
     *
     * @param changeStartedEvent change started event
     * @return predicate built from the filter
     */
    public static ChangeStartedIntegrationEvent fromDomainEvent(ChangeStartedEvent changeStartedEvent) {
        return ChangeStartedIntegrationEvent.builder()
                .eventId(changeStartedEvent.getEventId())
                .changeId(UUID.fromString(changeStartedEvent.getAggregateRootId().toString()))
                .changeKey(changeStartedEvent.getChangeKey().value())
                .title(changeStartedEvent.getTitle().value())
                .changeClientCampusId(changeStartedEvent.getChangeClientCampusId().value())
                .changeLeadId(changeStartedEvent.getChangeLeadId().value())
                .teamLeadIds(changeStartedEvent.getTeamLeadIds().stream()
                        .map(teamLeadId -> teamLeadId.value()).toList())
                .occurredOn(changeStartedEvent.getOccurredOn())
                .build();
    }
}
