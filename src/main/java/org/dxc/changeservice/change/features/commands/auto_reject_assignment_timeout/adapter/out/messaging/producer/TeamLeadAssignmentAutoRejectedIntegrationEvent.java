package org.dxc.changeservice.change.features.commands.auto_reject_assignment_timeout.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.TeamLeadAssignmentAutoRejectedEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.UUID;

/**
 * Integration event published when a Team Lead assignment is auto-rejected after timeout.
 *
 * @param eventId integration event identifier
 * @param changeId change aggregate identifier
 * @param changeKey change business key
 * @param changeTitle change title
 * @param changeLeadId Change Lead identifier
 * @param actionId action identifier
 * @param actionTitle action title
 * @param teamLeadId Team Lead identifier
 * @param reason auto-rejection reason
 * @param occurredOn event occurrence timestamp
 * @author SAADEN Yassin
 */
@Builder
@PublishToOutbox(domainEvent = TeamLeadAssignmentAutoRejectedEvent.class, eventType = "TEAM_LEAD_ASSIGNMENT_AUTO_REJECTED")
public record TeamLeadAssignmentAutoRejectedIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        String changeTitle,
        String changeClientCampusId,
        String changeLeadId,
        UUID actionId,
        String actionTitle,
        String teamLeadId,
        String reason,
        Instant occurredOn
) {
    /**
     * Maps the domain event to the public Kafka contract.
     *
     * @param event source domain event
     * @return integration event payload written to the outbox
     */
    public static TeamLeadAssignmentAutoRejectedIntegrationEvent fromDomainEvent(TeamLeadAssignmentAutoRejectedEvent event) {
        return TeamLeadAssignmentAutoRejectedIntegrationEvent.builder()
                .eventId(event.getEventId())
                .changeId(UUID.fromString(event.getAggregateRootId().toString()))
                .changeKey(event.getChangeKey().value())
                .changeTitle(event.getChangeTitle().value())
                .changeClientCampusId(event.getChangeClientCampusId().value())
                .changeLeadId(event.getChangeLeadId().value())
                .actionId(event.getActionId())
                .actionTitle(event.getActionTitle().value())
                .teamLeadId(event.getTeamLeadId().value())
                .reason(event.getReason())
                .occurredOn(event.getOccurredOn())
                .build();
    }
}
