package org.dxc.changeservice.change.features.commands.record_supplier_manager_decision.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.SupplierManagerDecisionRecordedEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.UUID;

/**
 * Consumed by: Notification Service (tell Change Lead the outcome).
 * Decision values: "APPROVED" | "REJECTED" | "REQUEST_REWORK"
 */
@Builder
@PublishToOutbox(domainEvent = SupplierManagerDecisionRecordedEvent.class, eventType = "SUPPLIER_MANAGER_DECISION_RECORDED")
/**
 * Outbound adapter supporting the supplier manager decision recorded integration event feature.
 *
 * @author SAADEN Yassin
 */
public record SupplierManagerDecisionRecordedIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        String decision,            // "APPROVED" | "REJECTED" | "REQUEST_REWORK"
        String justification,
        Instant occurredOn
) {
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
