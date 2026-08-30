package org.dxc.changeservice.change.features.commands.record_outsourcing_manager_decision.adapter.out.messaging.producer;

import org.dxc.changeservice.change.domain.events.OutsourcingManagerDecisionRecordedEvent;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.OutboxEventMapper;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Maps an outsourcing-manager decision to the public decision contract. */
@Component
public final class OutsourcingManagerDecisionRecordedIntegrationEventMapper
        implements OutboxEventMapper<OutsourcingManagerDecisionRecordedEvent, OutsourcingManagerDecisionRecordedIntegrationEvent> {

    /**
     * Creates a new instance of OutsourcingManagerDecisionRecordedIntegrationEventMapper.
     */
    public OutsourcingManagerDecisionRecordedIntegrationEventMapper() {
    }

    @Override
    public OutsourcingManagerDecisionRecordedIntegrationEvent map(OutsourcingManagerDecisionRecordedEvent event) {
        return new OutsourcingManagerDecisionRecordedIntegrationEvent(
                event.getEventId(), UUID.fromString(event.getAggregateRootId().toString()),
                event.getChangeKey().value(), event.getChangeTitle().value(), event.getClientCampusId().value(),
                event.getOwnerCampusId().value(), event.getChangeLeadId().value(), event.getDecision().name(),
                event.getJustification(), event.getOccurredOn()
        );
    }
}
