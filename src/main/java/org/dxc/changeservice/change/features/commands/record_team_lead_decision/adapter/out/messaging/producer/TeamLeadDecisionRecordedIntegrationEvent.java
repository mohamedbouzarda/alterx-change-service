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
 * Initializes TeamLeadDecisionRecordedIntegrationEvent with its required collaborators.
 *
 * @param eventId event id
 * @param changeId change id
 * @param changeKey change key
 * @param changeTitle change title
 * @param changeLeadId change lead id
 * @param actionId action id
 * @param actionTitle action title
 * @param teamLeadId team lead id
 * @param decision decision
 * @param justification justification
 * @param occurredOn occurred on
 */

@PublishToOutbox(domainEvent = TeamLeadDecisionRecordedEvent.class, eventType = "TEAM_LEAD_DECISION_RECORDED")
public record TeamLeadDecisionRecordedIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        String changeTitle,
        String changeClientCampusId,
        String changeLeadId,
        UUID actionId,
        String actionTitle,
        UUID assignmentId,
        String resultingActionStatus,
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
                .changeClientCampusId(event.getChangeClientCampusId().value())
                .changeLeadId(event.getChangeLeadId().value())
                .actionId(event.getActionId())
                .actionTitle(event.getActionTitle().value())
                .assignmentId(event.getAssignmentId())
                .resultingActionStatus(event.getResultingActionStatus().name())
                .teamLeadId(event.getTeamLeadId().value())
                .decision(event.getDecision().name())
                .justification(event.getJustification())
                .occurredOn(event.getOccurredOn())
                .build();
    }
}
