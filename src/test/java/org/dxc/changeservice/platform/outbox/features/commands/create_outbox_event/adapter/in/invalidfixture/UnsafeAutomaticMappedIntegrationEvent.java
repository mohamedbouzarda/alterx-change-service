package org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.invalidfixture;

import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.From;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.util.UUID;

/** Test-only contract that must be rejected because automatic mapping does not convert types. */
@PublishToOutbox(
        domainEvent = UnsafeAutomaticMappingDomainEvent.class,
        eventType = "UNSAFE_AUTOMATIC_MAPPING_TEST"
)
public record UnsafeAutomaticMappedIntegrationEvent(
        @From("aggregateRootId") UUID changeId
) {
}
