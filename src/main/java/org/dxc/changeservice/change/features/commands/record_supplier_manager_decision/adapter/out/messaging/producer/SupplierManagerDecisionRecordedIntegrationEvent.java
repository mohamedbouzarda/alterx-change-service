package org.dxc.changeservice.change.features.commands.record_supplier_manager_decision.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.SupplierManagerDecisionRecordedEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.UUID;
/**
 * Integration event payload for supplier manager decision recorded.
 * <p>
 * Consumed by downstream services through the transactional outbox relay.
 *
 * @param eventId integration event identifier
 * @param changeId change aggregate identifier
 * @param changeKey change business key
 * @param decision recorded review decision
 * @param justification decision justification text
 * @param occurredOn event occurrence timestamp
 * @author SAADEN Yassin
 */

@Builder
@PublishToOutbox(domainEvent = SupplierManagerDecisionRecordedEvent.class, eventType = "SUPPLIER_MANAGER_DECISION_RECORDED")
public record SupplierManagerDecisionRecordedIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        String decision,            // "APPROVED" | "REJECTED" | "REQUEST_REWORK"
        String justification,
        Instant occurredOn
) {
    /**
     * Creates the integration event from the domain event.
     *
     * @param supplierManagerDecisionRecordedEvent supplier manager decision recorded event value
     * @return predicate built from the filter
     */
    public static SupplierManagerDecisionRecordedIntegrationEvent fromDomainEvent(SupplierManagerDecisionRecordedEvent supplierManagerDecisionRecordedEvent) {
        return SupplierManagerDecisionRecordedIntegrationEvent.builder()
                .eventId(supplierManagerDecisionRecordedEvent.getEventId())
                .changeId(UUID.fromString(supplierManagerDecisionRecordedEvent.getAggregateRootId().toString()))
                .changeKey(supplierManagerDecisionRecordedEvent.getChangeKey().value())
                .decision(supplierManagerDecisionRecordedEvent.getDecision().name())
                .justification(supplierManagerDecisionRecordedEvent.getJustification())
                .occurredOn(supplierManagerDecisionRecordedEvent.getOccurredOn())
                .build();
    }
}
