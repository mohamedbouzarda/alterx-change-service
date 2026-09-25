package org.dxc.changeservice.change.features.commands.record_team_lead_decision.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.TeamLeadDecisionRecordedEvent;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.UUID;

/**
 * Outbox payload emitted when a Team Lead records a decision for an action assignment.
 *
 * <p>The payload is a versioned integration contract. It carries the identifiers and campus context
 * consumers need for routing and notification without requiring a synchronous query to Change Service.</p>
 *
 * @param eventId unique integration-event identifier
 * @param changeId Change aggregate identifier
 * @param changeKey business identifier of the Change
 * @param changeTitle title captured when the decision was recorded
 * @param clientCampusId campus that requested the Change
 * @param ownerCampusId campus that owns the Change
 * @param changeLeadId Change Lead responsible for the Change
 * @param actionId Action identifier
 * @param actionTitle title captured when the decision was recorded
 * @param assignmentId review-assignment identifier
 * @param resultingActionStatus Action status after applying the decision
 * @param teamLeadId Team Lead who recorded the decision
 * @param decision recorded decision value
 * @param justification optional decision justification
 * @param occurredOn event occurrence timestamp
 */
@Builder
@PublishToOutbox(
        domainEvent = TeamLeadDecisionRecordedEvent.class,
        eventType = "TEAM_LEAD_DECISION_RECORDED",
        mapper = TeamLeadDecisionRecordedIntegrationEventMapper.class
)
public record TeamLeadDecisionRecordedIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        String changeTitle,
        String clientCampusId,
        String ownerCampusId,
        String changeLeadId,
        UUID actionId,
        String actionKey,
        String actionTitle,
        UUID assignmentId,
        String resultingActionStatus,
        String teamLeadId,
        String decision,
        String justification,
        Instant occurredOn
) {
}
