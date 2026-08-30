package org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.fixture;

import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.DefaultValue;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.From;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.UUID;

/** Test-only integration contract with deliberately different component order. */
@PublishToOutbox(
        domainEvent = AutomaticMappingDomainEvent.class,
        eventType = "AUTOMATIC_MAPPING_TEST"
)
public record AutomaticMappedIntegrationEvent(
        Instant occurredOn,
        @From("aggregateRootId") UUID changeIdentifier,
        UUID eventId,
        @DefaultValue("1") int contractVersion
) {
}
