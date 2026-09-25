package org.dxc.changeservice.change.features.commands.mark_action_as_done.adapter.out.messaging.producer;

import org.dxc.changeservice.change.domain.events.ActionCompletedEvent;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.OutboxEventMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

/** Maps an action-completed domain event to its notification contract. */
@Component
public final class ActionCompletedIntegrationEventMapper
        implements OutboxEventMapper<ActionCompletedEvent, ActionCompletedIntegrationEvent> {

    /**
     * Creates a new instance of ActionCompletedIntegrationEventMapper.
     */
    public ActionCompletedIntegrationEventMapper() {
    }

    @Override
    public ActionCompletedIntegrationEvent map(ActionCompletedEvent event) {
        return new ActionCompletedIntegrationEvent(
                event.getEventId(),
                UUID.fromString(event.getAggregateRootId().toString()),
                event.getChangeKey().value(),
                event.getChangeTitle().value(),
                event.getClientCampusId().value(),
                event.getOwnerCampusId().value(),
                event.getChangeLeadId().value(),
                event.getActionId(),
                event.getActionKey() != null ? event.getActionKey().value() : null,
                event.getActionTitle().value(),
                event.getTeamLeadIds().stream().map(teamLeadId -> teamLeadId.value()).toList(),
                List.of("CHANGE_MANAGER"),
                event.getOccurredOn()
        );
    }
}
