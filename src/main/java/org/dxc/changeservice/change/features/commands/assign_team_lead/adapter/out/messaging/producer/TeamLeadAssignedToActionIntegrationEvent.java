package org.dxc.changeservice.change.features.commands.assign_team_lead.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.TeamLeadAssignedToActionEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.UUID;

/**
 * Fired each time a single Team Lead is assigned to an Action.
 * Consumed by: Notification Service (auto-notify the team lead immediately if preference is set).
 */
@Builder
@PublishToOutbox(domainEvent = TeamLeadAssignedToActionEvent.class, eventType = "TEAM_LEAD_ASSIGNED_TO_ACTION")
/**
 * Outbound adapter supporting the team lead assigned to action integration event feature.
 *
 * @author SAADEN Yassin
 */
public record TeamLeadAssignedToActionIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        UUID actionId,
        String teamLeadId,
        Instant occurredOn
) {
    public static TeamLeadAssignedToActionIntegrationEvent fromDomainEvent(TeamLeadAssignedToActionEvent teamLeadAssignedToActionEvent) {
        return TeamLeadAssignedToActionIntegrationEvent.builder()
                .eventId(teamLeadAssignedToActionEvent.getEventId())
                .changeId(UUID.fromString(teamLeadAssignedToActionEvent.getAggregateRootId().toString()))
                .changeKey(teamLeadAssignedToActionEvent.getChangeKey().value())
                .actionId(teamLeadAssignedToActionEvent.getActionId())
                .teamLeadId(teamLeadAssignedToActionEvent.getTeamLeadId().value())
                .occurredOn(teamLeadAssignedToActionEvent.getOccurredOn())
                .build();
    }
}
