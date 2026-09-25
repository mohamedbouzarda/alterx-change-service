package org.dxc.changeservice.change.features.commands.record_team_lead_decision.adapter.out.messaging.producer;

import org.dxc.changeservice.change.domain.events.TeamLeadDecisionRecordedEvent;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.OutboxEventMapper;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Maps a Team Lead decision to the stable assignment-decision contract. */
@Component
public final class TeamLeadDecisionRecordedIntegrationEventMapper
        implements OutboxEventMapper<TeamLeadDecisionRecordedEvent, TeamLeadDecisionRecordedIntegrationEvent> {

    /**
     * Creates a new instance of TeamLeadDecisionRecordedIntegrationEventMapper.
     */
    public TeamLeadDecisionRecordedIntegrationEventMapper() {
    }

    @Override
    public TeamLeadDecisionRecordedIntegrationEvent map(TeamLeadDecisionRecordedEvent event) {
        return new TeamLeadDecisionRecordedIntegrationEvent(
                event.getEventId(), UUID.fromString(event.getAggregateRootId().toString()),
                event.getChangeKey().value(), event.getChangeTitle().value(), event.getClientCampusId().value(),
                event.getOwnerCampusId().value(), event.getChangeLeadId().value(), event.getActionId(),
                event.getActionKey() != null ? event.getActionKey().value() : null,
                event.getActionTitle().value(), event.getAssignmentId(), event.getResultingActionStatus().name(),
                event.getTeamLeadId().value(), event.getDecision().name(), event.getJustification(),
                event.getOccurredOn()
        );
    }
}
