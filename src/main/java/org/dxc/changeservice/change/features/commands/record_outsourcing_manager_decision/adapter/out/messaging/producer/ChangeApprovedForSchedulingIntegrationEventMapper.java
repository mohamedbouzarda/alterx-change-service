package org.dxc.changeservice.change.features.commands.record_outsourcing_manager_decision.adapter.out.messaging.producer;

import org.dxc.changeservice.change.domain.events.ChangeApprovedForSchedulingEvent;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.OutboxEventMapper;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Maps the approval domain event to the minimal scheduling contract. */
@Component
public final class ChangeApprovedForSchedulingIntegrationEventMapper
        implements OutboxEventMapper<ChangeApprovedForSchedulingEvent, ChangeApprovedForSchedulingIntegrationEvent> {

    /**
     * Creates a new instance of ChangeApprovedForSchedulingIntegrationEventMapper.
     */
    public ChangeApprovedForSchedulingIntegrationEventMapper() {
    }

    @Override
    public ChangeApprovedForSchedulingIntegrationEvent map(ChangeApprovedForSchedulingEvent event) {
        return new ChangeApprovedForSchedulingIntegrationEvent(
                event.getEventId(),
                UUID.fromString(event.getAggregateRootId().toString()),
                event.getOccurredOn()
        );
    }
}
