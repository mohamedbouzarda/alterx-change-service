package org.dxc.changeservice.change.features.commands.notify_assigned_team_leads.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.TeamLeadsNotificationRequestedEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Fired when the Change Lead explicitly requests bulk notification to all pending team leads.
 * Consumed by: Notification Service (send one notification per assignment entry).
 */
@Builder
@PublishToOutbox(domainEvent = TeamLeadsNotificationRequestedEvent.class, eventType = "TEAM_LEADS_NOTIFICATION_REQUESTED")
/**
 * Outbound adapter supporting the team leads notification requested integration event feature.
 *
 * @author SAADEN Yassin
 */
public record TeamLeadsNotificationRequestedIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        List<PendingAssignmentItem> pendingAssignments,
        Instant occurredOn
) {
    /**
     * Each entry is one (actionId, teamLeadId) pair — Notification Service
     * sends one targeted message per entry.
     */
    public record PendingAssignmentItem(
            UUID actionId,
            String teamLeadId
    ) {
    }

    public static TeamLeadsNotificationRequestedIntegrationEvent fromDomainEvent(TeamLeadsNotificationRequestedEvent teamLeadsNotificationRequestedEvent) {
        List<PendingAssignmentItem> pendingAssignments = teamLeadsNotificationRequestedEvent.getPendingAssignments().stream().map(
                pendingAssignment -> new PendingAssignmentItem(
                        pendingAssignment.actionId(),
                        pendingAssignment.teamLeadId().value()
                )
        ).toList();
        return TeamLeadsNotificationRequestedIntegrationEvent.builder()
                .eventId(teamLeadsNotificationRequestedEvent.getEventId())
                .changeId(UUID.fromString(teamLeadsNotificationRequestedEvent.getAggregateRootId().toString()))
                .changeKey(teamLeadsNotificationRequestedEvent.getChangeKey().value())
                .pendingAssignments(pendingAssignments)
                .occurredOn(teamLeadsNotificationRequestedEvent.getOccurredOn())
                .build();
    }
}
