package org.dxc.changeservice.change.features.commands.submit_to_supplier_manager.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.ChangeSubmittedToReviewEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.UUID;

/**
 * Consumed by: Review Service (create a pending review case for the Supplier Manager).
 */
@Builder
@PublishToOutbox(domainEvent = ChangeSubmittedToReviewEvent.class, eventType = "CHANGE_SUBMITTED_FOR_SUPPLIER_REVIEW")
/**
 * Outbound adapter supporting the change submitted to review integration event feature.
 *
 * @author SAADEN Yassin
 */
public record ChangeSubmittedToReviewIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        String title,
        String changeLeadId,
        String riskLevel,
        int riskScore,
        Instant occurredOn
) {
    public static ChangeSubmittedToReviewIntegrationEvent fromDomainEvent(ChangeSubmittedToReviewEvent changeSubmittedToReviewEvent) {
        return ChangeSubmittedToReviewIntegrationEvent.builder()
                .eventId(changeSubmittedToReviewEvent.getEventId())
                .changeId(UUID.fromString(changeSubmittedToReviewEvent.getAggregateRootId().toString()))
                .changeKey(changeSubmittedToReviewEvent.getChangeKey().value())
                .title(changeSubmittedToReviewEvent.getTitle().value())
                .changeLeadId(changeSubmittedToReviewEvent.getChangeLeadId().value())
                .riskLevel(changeSubmittedToReviewEvent.getRiskLevel().name())
                .riskScore(changeSubmittedToReviewEvent.getRiskScore())
                .occurredOn(changeSubmittedToReviewEvent.getOccurredOn())
                .build();
    }
}
