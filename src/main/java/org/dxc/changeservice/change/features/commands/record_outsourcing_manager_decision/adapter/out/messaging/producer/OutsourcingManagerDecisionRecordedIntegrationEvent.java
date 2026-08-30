package org.dxc.changeservice.change.features.commands.record_outsourcing_manager_decision.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.OutsourcingManagerDecisionRecordedEvent;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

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
 * @param changeTitle change title
 * @param clientCampusId client campus identifier
 * @param ownerCampusId owner campus identifier
 * @param changeLeadId Change Lead identifier
 * @param occurredOn event occurrence timestamp
 */
@Builder
@PublishToOutbox(
        domainEvent = OutsourcingManagerDecisionRecordedEvent.class,
        eventType = "OUTSOURCING_MANAGER_DECISION_RECORDED",
        mapper = OutsourcingManagerDecisionRecordedIntegrationEventMapper.class
)
public record OutsourcingManagerDecisionRecordedIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        String changeTitle,
        String clientCampusId,
        String ownerCampusId,
        String changeLeadId,
        String decision,            // "APPROVED" | "REJECTED" | "REQUEST_REWORK"
        String justification,
        Instant occurredOn
) {
}
