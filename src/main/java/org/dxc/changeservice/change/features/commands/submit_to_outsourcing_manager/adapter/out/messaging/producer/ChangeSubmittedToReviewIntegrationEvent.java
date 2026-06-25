package org.dxc.changeservice.change.features.commands.submit_to_outsourcing_manager.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.ChangeSubmittedToReviewEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.UUID;
/**
 * Integration event payload for change submitted to review.
 *
 * @param eventId integration event identifier
 * @param changeId change aggregate identifier
 * @param changeKey change business key
 * @param title title text
 * @param changeLeadId Change Lead identifier
 * @param riskLevel derived risk level
 * @param riskScore derived risk score
 * @param occurredOn event occurrence timestamp
 * @author SAADEN Yassin
 */

@Builder
@PublishToOutbox(domainEvent = ChangeSubmittedToReviewEvent.class, eventType = "CHANGE_SUBMITTED_FOR_OUTSOURCING_REVIEW")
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
    /**
     * Creates the integration event from the domain event.
     *
     * @param changeSubmittedToReviewEvent change submitted to review event
     * @return predicate built from the filter
     */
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
