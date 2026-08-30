package org.dxc.changeservice.change.features.commands.start_change_execution.adapter.out.messaging.producer;

import org.dxc.changeservice.change.domain.events.ChangeStartedEvent;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.OutboxEventMapper;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Maps a started-change domain event to its execution notification contract. */
@Component
public final class ChangeStartedIntegrationEventMapper
        implements OutboxEventMapper<ChangeStartedEvent, ChangeStartedIntegrationEvent> {

    /**
     * Creates a new instance of ChangeStartedIntegrationEventMapper.
     */
    public ChangeStartedIntegrationEventMapper() {
    }

    @Override
    public ChangeStartedIntegrationEvent map(ChangeStartedEvent event) {
        return new ChangeStartedIntegrationEvent(
                event.getEventId(), UUID.fromString(event.getAggregateRootId().toString()),
                event.getChangeKey().value(), event.getTitle().value(), event.getClientCampusId().value(),
                event.getOwnerCampusId().value(), event.getChangeLeadId().value(),
                event.getTeamLeadIds().stream().map(teamLeadId -> teamLeadId.value()).toList(),
                event.getOccurredOn()
        );
    }
}
