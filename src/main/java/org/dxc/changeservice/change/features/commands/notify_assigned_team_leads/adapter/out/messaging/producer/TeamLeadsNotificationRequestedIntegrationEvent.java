package org.dxc.changeservice.change.features.commands.notify_assigned_team_leads.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.TeamLeadsNotificationRequestedEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
/**
 * Integration event published when the Change Lead requests notifications for
 * pending Team Lead assignments.
 * <p>
 * The Notification Service consumes this payload and sends one targeted
 * notification per pending assignment entry.
 *
 * @param eventId integration event identifier
 * @param changeId change aggregate identifier
 * @param changeKey change business key
 * @param pendingAssignments pending Team Lead assignments to notify
 * @param occurredOn event occurrence timestamp
 * @author SAADEN Yassin
 */

@Builder
@PublishToOutbox(domainEvent = TeamLeadsNotificationRequestedEvent.class, eventType = "TEAM_LEADS_NOTIFICATION_REQUESTED")
public record TeamLeadsNotificationRequestedIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        List<PendingAssignmentItem> pendingAssignments,
        Instant occurredOn
) {
    /**
     * Notification target for one pending action assignment.
     *
     * @param actionId action identifier
     * @param teamLeadId Team Lead identifier
     */

    public record PendingAssignmentItem(
            UUID actionId,
            String teamLeadId
    ) {
    }

    /**
     * Creates the integration event from the domain event.
     *
     * @param event event value
     * @return predicate built from the filter
     */
    public static TeamLeadsNotificationRequestedIntegrationEvent fromDomainEvent(TeamLeadsNotificationRequestedEvent event) {
        List<PendingAssignmentItem> pendingAssignments = event.getPendingAssignments().stream().map(
                pendingAssignment -> new PendingAssignmentItem(
                        pendingAssignment.actionId(),
                        pendingAssignment.teamLeadId().value()
                )
        ).toList();
        return TeamLeadsNotificationRequestedIntegrationEvent.builder()
                .eventId(event.getEventId())
                .changeId(UUID.fromString(event.getAggregateRootId().toString()))
                .changeKey(event.getChangeKey().value())
                .pendingAssignments(pendingAssignments)
                .occurredOn(event.getOccurredOn())
                .build();
    }
}
