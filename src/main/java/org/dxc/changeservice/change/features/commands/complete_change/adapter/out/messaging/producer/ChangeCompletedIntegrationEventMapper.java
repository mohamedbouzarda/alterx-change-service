package org.dxc.changeservice.change.features.commands.complete_change.adapter.out.messaging.producer;

import org.dxc.changeservice.change.domain.events.ChangeCompletedEvent;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.OutboxEventMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

/** Maps completion details to the notification contract. */
@Component
public final class ChangeCompletedIntegrationEventMapper
        implements OutboxEventMapper<ChangeCompletedEvent, ChangeCompletedIntegrationEvent> {

    /**
     * Creates a new instance of ChangeCompletedIntegrationEventMapper.
     */
    public ChangeCompletedIntegrationEventMapper() {
    }

    @Override
    public ChangeCompletedIntegrationEvent map(ChangeCompletedEvent event) {
        return new ChangeCompletedIntegrationEvent(
                event.getEventId(), UUID.fromString(event.getAggregateRootId().toString()),
                event.getChangeKey().value(), event.getTitle().value(), event.getClientCampusId().value(),
                event.getOwnerCampusId().value(), event.getChangeLeadId().value(),
                event.getTeamLeadIds().stream().map(teamLeadId -> teamLeadId.value()).toList(),
                List.of("CHANGE_MANAGER", "OUTSOURCING_MANAGER"), event.getOccurredOn()
        );
    }
}
