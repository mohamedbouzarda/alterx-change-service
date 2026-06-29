package org.dxc.changeservice.change.features.commands.assign_team_lead.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.TeamLeadAssignedToActionEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.UUID;
/**
 * Integration event payload for team lead assigned to action.
 * <p>
 * Consumed by downstream services through the transactional outbox relay.
 *
 * @param eventId integration event identifier
 * @param changeId change aggregate identifier
 * @param changeKey change business key
 * @param actionId action identifier
 * @param teamLeadId Team Lead identifier
 * @param occurredOn event occurrence timestamp
 * @author SAADEN Yassin
 */

@Builder
@PublishToOutbox(domainEvent = TeamLeadAssignedToActionEvent.class, eventType = "TEAM_LEAD_ASSIGNED_TO_ACTION")
public record TeamLeadAssignedToActionIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        UUID actionId,
        UUID assignmentId,
        UUID previousAssignmentId,
        String teamLeadId,
        String assignmentReason,
        Instant occurredOn
) {
    /**
     * Creates the integration event from the domain event.
     *
     * @param teamLeadAssignedToActionEvent team lead assigned to action event
     * @return predicate built from the filter
     */
    public static TeamLeadAssignedToActionIntegrationEvent fromDomainEvent(TeamLeadAssignedToActionEvent teamLeadAssignedToActionEvent) {
        return TeamLeadAssignedToActionIntegrationEvent.builder()
                .eventId(teamLeadAssignedToActionEvent.getEventId())
                .changeId(UUID.fromString(teamLeadAssignedToActionEvent.getAggregateRootId().toString()))
                .changeKey(teamLeadAssignedToActionEvent.getChangeKey().value())
                .actionId(teamLeadAssignedToActionEvent.getActionId())
                .assignmentId(teamLeadAssignedToActionEvent.getAssignmentId())
                .previousAssignmentId(teamLeadAssignedToActionEvent.getPreviousAssignmentId())
                .teamLeadId(teamLeadAssignedToActionEvent.getTeamLeadId().value())
                .assignmentReason(teamLeadAssignedToActionEvent.getAssignmentReason().name())
                .occurredOn(teamLeadAssignedToActionEvent.getOccurredOn())
                .build();
    }
}
