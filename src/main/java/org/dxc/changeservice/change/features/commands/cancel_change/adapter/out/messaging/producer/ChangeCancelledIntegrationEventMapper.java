package org.dxc.changeservice.change.features.commands.cancel_change.adapter.out.messaging.producer;

import org.dxc.changeservice.change.domain.events.ChangeCancelledEvent;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.OutboxEventMapper;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Maps cancellation details to the stable cancellation contract. */
@Component
public final class ChangeCancelledIntegrationEventMapper
        implements OutboxEventMapper<ChangeCancelledEvent, ChangeCancelledIntegrationEvent> {

    /**
     * Creates a new instance of ChangeCancelledIntegrationEventMapper.
     */
    public ChangeCancelledIntegrationEventMapper() {
    }

    @Override
    public ChangeCancelledIntegrationEvent map(ChangeCancelledEvent event) {
        return new ChangeCancelledIntegrationEvent(
                event.getEventId(), UUID.fromString(event.getAggregateRootId().toString()),
                event.getChangeKey().value(), event.getClientCampusId().value(), event.getOwnerCampusId().value(),
                event.getChangeTitle().value(), event.getCancelledByUserId().value(),
                event.getTeamLeadIds().stream().map(teamLeadId -> teamLeadId.value()).toList(),
                event.getOccurredOn()
        );
    }
}
