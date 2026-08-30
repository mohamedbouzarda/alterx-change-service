package org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.fixture;

import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.UUID;

/** Test-only integration contract mapped explicitly. */
@PublishToOutbox(
        domainEvent = CustomMappingDomainEvent.class,
        eventType = "CUSTOM_MAPPING_TEST",
        mapper = CustomTestOutboxEventMapper.class
)
public record CustomMappedIntegrationEvent(
        UUID aggregateId,
        String transformedData,
        Instant occurredOn
) {
}
