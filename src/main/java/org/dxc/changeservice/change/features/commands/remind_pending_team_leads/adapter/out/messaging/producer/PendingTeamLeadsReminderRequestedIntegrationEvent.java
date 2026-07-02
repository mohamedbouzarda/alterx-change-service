package org.dxc.changeservice.change.features.commands.remind_pending_team_leads.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.PendingTeamLeadsReminderRequestedEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
/**
 * Integration event published when the Change Lead requests reminders for
 * pending Team Lead assignments.
 * <p>
 * The Notification Service consumes this payload and sends one targeted
 * reminder per pending assignment entry.
 *
 * @param eventId integration event identifier
 * @param changeId change aggregate identifier
 * @param changeKey change business key
 * @param pendingAssignments pending Team Lead assignments to notify
 * @param occurredOn event occurrence timestamp
 * @author SAADEN Yassin
 */

@Builder
@PublishToOutbox(domainEvent = PendingTeamLeadsReminderRequestedEvent.class, eventType = "PENDING_TEAM_LEADS_REMINDER_REQUESTED")
public record PendingTeamLeadsReminderRequestedIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        String changeTitle,
        String changeClientCampusId,
        List<PendingAssignmentItem> pendingAssignments,
        Instant occurredOn
) {
    /**
     * Reminder target for one pending action assignment.
     *
     * @param actionId action identifier
     * @param teamLeadId Team Lead identifier
     */

    public record PendingAssignmentItem(
            UUID actionId,
            String actionTitle,
            String teamLeadId
    ) {
    }

    /**
     * Creates the integration event from the domain event.
     *
     * @param event event
     * @return predicate built from the filter
     */
    public static PendingTeamLeadsReminderRequestedIntegrationEvent fromDomainEvent(PendingTeamLeadsReminderRequestedEvent event) {
        List<PendingAssignmentItem> pendingAssignments = event.getPendingAssignments().stream().map(
                pendingAssignment -> new PendingAssignmentItem(
                        pendingAssignment.actionId(),
                        pendingAssignment.actionTitle().value(),
                        pendingAssignment.teamLeadId().value()
                )
        ).toList();
        return PendingTeamLeadsReminderRequestedIntegrationEvent.builder()
                .eventId(event.getEventId())
                .changeId(UUID.fromString(event.getAggregateRootId().toString()))
                .changeKey(event.getChangeKey().value())
                .changeTitle(event.getChangeTitle().value())
                .changeClientCampusId(event.getChangeClientCampusId().value())
                .pendingAssignments(pendingAssignments)
                .occurredOn(event.getOccurredOn())
                .build();
    }
}
