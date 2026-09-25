package org.dxc.changeservice.change.features.commands.auto_reject_assignment_timeout.adapter.out.messaging.producer;

import org.dxc.changeservice.change.domain.events.TeamLeadAssignmentAutoRejectedEvent;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.OutboxEventMapper;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Maps assignment timeout details to the notification contract. */
@Component
public final class TeamLeadAssignmentAutoRejectedIntegrationEventMapper
        implements OutboxEventMapper<TeamLeadAssignmentAutoRejectedEvent, TeamLeadAssignmentAutoRejectedIntegrationEvent> {

    /**
     * Creates a new instance of TeamLeadAssignmentAutoRejectedIntegrationEventMapper.
     */
    public TeamLeadAssignmentAutoRejectedIntegrationEventMapper() {
    }

    @Override
    public TeamLeadAssignmentAutoRejectedIntegrationEvent map(TeamLeadAssignmentAutoRejectedEvent event) {
        return new TeamLeadAssignmentAutoRejectedIntegrationEvent(
                event.getEventId(), UUID.fromString(event.getAggregateRootId().toString()),
                event.getChangeKey().value(), event.getChangeTitle().value(),
                event.getClientCampusId().value(), event.getOwnerCampusId().value(),
                event.getChangeLeadId().value(), event.getActionId(),
                event.getActionKey() != null ? event.getActionKey().value() : null,
                event.getActionTitle().value(),
                event.getTeamLeadId().value(), event.getReason(), event.getOccurredOn()
        );
    }
}
