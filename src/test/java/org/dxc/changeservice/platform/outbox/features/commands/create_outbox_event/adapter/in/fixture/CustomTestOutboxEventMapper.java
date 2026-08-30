package org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.fixture;

import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.OutboxEventMapper;

import java.util.UUID;

/** Test-only explicit mapper for {@link CustomMappingDomainEvent}. */
public final class CustomTestOutboxEventMapper implements OutboxEventMapper<CustomMappingDomainEvent, CustomMappedIntegrationEvent> {

    @Override
    public CustomMappedIntegrationEvent map(CustomMappingDomainEvent domainEvent) {
        return new CustomMappedIntegrationEvent(
                (UUID) domainEvent.getAggregateRootId(),
                domainEvent.getRawPayload().toUpperCase(),
                domainEvent.getOccurredOn()
        );
    }
}
