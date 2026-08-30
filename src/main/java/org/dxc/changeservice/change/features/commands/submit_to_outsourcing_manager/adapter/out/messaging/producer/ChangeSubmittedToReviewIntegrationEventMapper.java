package org.dxc.changeservice.change.features.commands.submit_to_outsourcing_manager.adapter.out.messaging.producer;

import org.dxc.changeservice.change.domain.events.ChangeSubmittedToReviewEvent;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.OutboxEventMapper;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Maps a submitted-for-review domain event to its scheduler-facing contract. */
@Component
public final class ChangeSubmittedToReviewIntegrationEventMapper
        implements OutboxEventMapper<ChangeSubmittedToReviewEvent, ChangeSubmittedToReviewIntegrationEvent> {

    /**
     * Creates a new instance of ChangeSubmittedToReviewIntegrationEventMapper.
     */
    public ChangeSubmittedToReviewIntegrationEventMapper() {
    }

    @Override
    public ChangeSubmittedToReviewIntegrationEvent map(ChangeSubmittedToReviewEvent event) {
        return new ChangeSubmittedToReviewIntegrationEvent(
                event.getEventId(),
                UUID.fromString(event.getAggregateRootId().toString()),
                event.getOccurredOn()
        );
    }
}
