package org.dxc.changeservice.change.features.commands.record_outsourcing_manager_decision.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.OutsourcingManagerDecisionRecordedEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.UUID;
/**
 * Integration event payload for outsourcing manager decision recorded.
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
@PublishToOutbox(domainEvent = OutsourcingManagerDecisionRecordedEvent.class, eventType = "OUTSOURCING_MANAGER_DECISION_RECORDED")
public record OutsourcingManagerDecisionRecordedIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        String changeTitle,
        String changeClientCampusId,
        String changeLeadId,
        String decision,            // "APPROVED" | "REJECTED" | "REQUEST_REWORK"
        String justification,
        Instant occurredOn
) {
    /**
     * Creates the integration event from the domain event.
     *
     * @param outsourcingManagerDecisionRecordedEvent outsourcing manager decision recorded event
     * @return predicate built from the filter
     */
    public static OutsourcingManagerDecisionRecordedIntegrationEvent fromDomainEvent(OutsourcingManagerDecisionRecordedEvent outsourcingManagerDecisionRecordedEvent) {
        return OutsourcingManagerDecisionRecordedIntegrationEvent.builder()
                .eventId(outsourcingManagerDecisionRecordedEvent.getEventId())
                .changeId(UUID.fromString(outsourcingManagerDecisionRecordedEvent.getAggregateRootId().toString()))
                .changeKey(outsourcingManagerDecisionRecordedEvent.getChangeKey().value())
                .changeTitle(outsourcingManagerDecisionRecordedEvent.getChangeTitle().value())
                .changeClientCampusId(outsourcingManagerDecisionRecordedEvent.getChangeClientCampusId().value())
                .changeLeadId(outsourcingManagerDecisionRecordedEvent.getChangeLeadId().value())
                .decision(outsourcingManagerDecisionRecordedEvent.getDecision().name())
                .justification(outsourcingManagerDecisionRecordedEvent.getJustification())
                .occurredOn(outsourcingManagerDecisionRecordedEvent.getOccurredOn())
                .build();
    }
}
