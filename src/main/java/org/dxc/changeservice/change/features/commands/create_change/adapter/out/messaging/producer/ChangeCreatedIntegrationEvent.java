package org.dxc.changeservice.change.features.commands.create_change.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.ChangeCreatedEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.UUID;

/**
 * Public integration event published when a Change is created.
 * Consumed by: Notification Service (alert Change Lead), Audit Service.
 * <p>
 * IMPORTANT: This is the PUBLIC contract. Once published, field names and types
 * must never change without a versioning strategy. Other services depend on this shape.
 */
@Builder
@PublishToOutbox(domainEvent = ChangeCreatedEvent.class, eventType = "CHANGE_CREATED")
/**
 * Outbound adapter supporting the change created integration event feature.
 *
 * @author SAADEN Yassin
 */
public record ChangeCreatedIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,           // "CHG-202604-0042" — plain String, not ChangeKey VO
        String title,
        String changeLeadId,        // Keycloak subject UUID of the Change Lead
        String riskLevel,           // "LOW" | "MEDIUM" | "HIGH" | "CRITICAL"
        int riskScore,
        String probability,         // enum name as String
        String impactLevel,         // enum name as String
        Instant occurredOn
) {
    public static ChangeCreatedIntegrationEvent fromDomainEvent(ChangeCreatedEvent changeCreatedEvent) {
        return ChangeCreatedIntegrationEvent.builder()
                .eventId(changeCreatedEvent.getEventId())
                .changeId(UUID.fromString(changeCreatedEvent.getAggregateRootId().toString()))
                .changeKey(changeCreatedEvent.getChangeKey().value())
                .title(changeCreatedEvent.getTitle().value())
                .changeLeadId(changeCreatedEvent.getChangeLeadId().value())
                .riskLevel(changeCreatedEvent.getRiskLevel().name())
                .riskScore(changeCreatedEvent.getRiskScore())
                .probability(changeCreatedEvent.getProbability().name())
                .impactLevel(changeCreatedEvent.getImpactLevel().name())
                .occurredOn(changeCreatedEvent.getOccurredOn())
                .build();
    }
}
