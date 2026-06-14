package org.dxc.changeservice.change.features.commands.record_team_lead_decision.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.TeamLeadDecisionRecordedEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.UUID;
/**
 * Integration event published when a Team Lead records a review decision.
 * <p>
 * Consumed by the Notification Service to notify the Change Lead about the
 * action-level decision.
 *
 * @param eventId integration event identifier
 * @param changeId change aggregate identifier
 * @param changeKey change business key
 * @param changeTitle change title
 * @param changeLeadId Change Lead identifier
 * @param actionId action identifier
 * @param actionTitle action title
 * @param teamLeadId Team Lead identifier
 * @param decision recorded review decision
 * @param justification decision justification text
 * @param occurredOn event occurrence timestamp
 * @author SAADEN Yassin
 *
 */@Builder
/**
 * Creates a TeamLeadDecisionRecordedIntegrationEvent instance.
 *
 * @param eventId event id value
 * @param changeId change id value
 * @param changeKey change key value
 * @param changeTitle change title value
 * @param changeLeadId change lead id value
 * @param actionId action id value
 * @param actionTitle action title value
 * @param teamLeadId team lead id value
 * @param decision decision value
 * @param justification justification value
 * @param occurredOn occurred on value
 */

@PublishToOutbox(domainEvent = TeamLeadDecisionRecordedEvent.class, eventType = "TEAM_LEAD_DECISION_RECORDED")
public record TeamLeadDecisionRecordedIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        String changeTitle,
        String changeLeadId,
        UUID actionId,
        String actionTitle,
        String teamLeadId,
        String decision,
        String justification,
        Instant occurredOn
) {
    /**
     * Maps the domain event to the public Kafka contract.
     *
     * @param event source domain event
     * @return integration event payload written to the outbox
     */

    public static TeamLeadDecisionRecordedIntegrationEvent fromDomainEvent(TeamLeadDecisionRecordedEvent event) {
        return TeamLeadDecisionRecordedIntegrationEvent.builder()
                .eventId(event.getEventId())
                .changeId(UUID.fromString(event.getAggregateRootId().toString()))
                .changeKey(event.getChangeKey().value())
                .changeTitle(event.getChangeTitle().value())
                .changeLeadId(event.getChangeLeadId().value())
                .actionId(event.getActionId())
                .actionTitle(event.getActionTitle().value())
                .teamLeadId(event.getTeamLeadId().value())
                .decision(event.getDecision().name())
                .justification(event.getJustification())
                .occurredOn(event.getOccurredOn())
                .build();
    }
}
