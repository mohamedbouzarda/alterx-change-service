package org.dxc.changeservice.change.features.commands.remind_pending_team_leads.adapter.out.messaging.producer;

import org.dxc.changeservice.change.domain.events.PendingTeamLeadsReminderRequestedEvent;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.OutboxEventMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

/** Maps pending assignment reminder targets to the notification contract. */
@Component
public final class PendingTeamLeadsReminderRequestedIntegrationEventMapper
        implements OutboxEventMapper<PendingTeamLeadsReminderRequestedEvent, PendingTeamLeadsReminderRequestedIntegrationEvent> {

    /**
     * Creates a new instance of PendingTeamLeadsReminderRequestedIntegrationEventMapper.
     */
    public PendingTeamLeadsReminderRequestedIntegrationEventMapper() {
    }

    @Override
    public PendingTeamLeadsReminderRequestedIntegrationEvent map(PendingTeamLeadsReminderRequestedEvent event) {
        List<PendingTeamLeadsReminderRequestedIntegrationEvent.PendingAssignmentItem> pendingAssignments =
                event.getPendingAssignments().stream()
                        .map(assignment -> new PendingTeamLeadsReminderRequestedIntegrationEvent.PendingAssignmentItem(
                                assignment.actionId(),
                                assignment.actionKey() != null ? assignment.actionKey().value() : null,
                                assignment.actionTitle().value(),
                                assignment.teamLeadId().value()
                        ))
                        .toList();
        return new PendingTeamLeadsReminderRequestedIntegrationEvent(
                event.getEventId(), UUID.fromString(event.getAggregateRootId().toString()),
                event.getChangeKey().value(), event.getChangeTitle().value(), event.getClientCampusId().value(),
                event.getOwnerCampusId().value(), pendingAssignments, event.getOccurredOn()
        );
    }
}
