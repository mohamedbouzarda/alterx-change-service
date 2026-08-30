package org.dxc.changeservice.change.features.commands.mark_change_as_scheduled.adapter.out.messaging.producer;

import org.dxc.changeservice.change.domain.events.ChangeScheduledEvent;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.OutboxEventMapper;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Maps scheduling confirmation details to the integration contract. */
@Component
public final class ChangeScheduledIntegrationEventMapper
        implements OutboxEventMapper<ChangeScheduledEvent, ChangeScheduledIntegrationEvent> {

    /**
     * Creates a new instance of ChangeScheduledIntegrationEventMapper.
     */
    public ChangeScheduledIntegrationEventMapper() {
    }

    @Override
    public ChangeScheduledIntegrationEvent map(ChangeScheduledEvent event) {
        return new ChangeScheduledIntegrationEvent(
                event.getEventId(), UUID.fromString(event.getAggregateRootId().toString()),
                event.getChangeKey().value(), event.getChangeTitle().value(), event.getClientCampusId().value(),
                event.getOwnerCampusId().value(), event.getChangeLeadId().value(), event.getScheduleId(),
                event.getOccurredOn()
        );
    }
}
