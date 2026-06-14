package org.dxc.changeservice.change.features.commands.create_change.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.ChangeCreatedEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.UUID;
/**
 * Integration event payload for change created.
 *
 * @param eventId integration event identifier
 * @param changeId change aggregate identifier
 * @param changeKey change business key
 * @param title title text
 * @param changeLeadId Change Lead identifier
 * @param riskLevel derived risk level
 * @param riskScore derived risk score
 * @param probability risk probability input
 * @param impactLevel risk impact input
 * @param occurredOn event occurrence timestamp
 * @author SAADEN Yassin
 */

@Builder
@PublishToOutbox(domainEvent = ChangeCreatedEvent.class, eventType = "CHANGE_CREATED")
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
    /**
     * Creates the integration event from the domain event.
     *
     * @param changeCreatedEvent change created event value
     * @return predicate built from the filter
     */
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
