package org.dxc.changeservice.change.features.commands.remind_pending_team_leads.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.PendingTeamLeadsReminderRequestedEvent;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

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
 * @param changeTitle title of the change
 * @param clientCampusId client campus identifier
 * @param ownerCampusId owner campus identifier
 * @param pendingAssignments pending Team Lead assignments to notify
 * @param occurredOn event occurrence timestamp
 */
@Builder
@PublishToOutbox(
        domainEvent = PendingTeamLeadsReminderRequestedEvent.class,
        eventType = "PENDING_TEAM_LEADS_REMINDER_REQUESTED",
        mapper = PendingTeamLeadsReminderRequestedIntegrationEventMapper.class
)
public record PendingTeamLeadsReminderRequestedIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        String changeTitle,
        String clientCampusId,
        String ownerCampusId,
        List<PendingAssignmentItem> pendingAssignments,
        Instant occurredOn
) {
    /**
     * Reminder target for one pending action assignment.
     *
     * @param actionId action identifier
     * @param actionKey action business key
     * @param actionTitle action title
     * @param teamLeadId Team Lead identifier
     */
    public record PendingAssignmentItem(
            UUID actionId,
            String actionKey,
            String actionTitle,
            String teamLeadId
    ) {
    }
}
