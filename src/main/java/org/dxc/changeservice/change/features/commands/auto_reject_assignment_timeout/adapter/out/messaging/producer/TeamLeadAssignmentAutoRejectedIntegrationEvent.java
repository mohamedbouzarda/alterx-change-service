package org.dxc.changeservice.change.features.commands.auto_reject_assignment_timeout.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.TeamLeadAssignmentAutoRejectedEvent;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.UUID;

/**
 * Integration event published when a Team Lead assignment is auto-rejected after timeout.
 *
 * @param eventId integration event identifier
 * @param changeId change aggregate identifier
 * @param changeKey change business key
 * @param changeTitle change title
 * @param changeLeadId Change Lead identifier
 * @param actionId action identifier
 * @param actionTitle action title
 * @param teamLeadId Team Lead identifier
 * @param reason auto-rejection reason
 * @param clientCampusId client campus identifier
 * @param ownerCampusId owner campus identifier
 * @param occurredOn event occurrence timestamp
 */
@Builder
@PublishToOutbox(
        domainEvent = TeamLeadAssignmentAutoRejectedEvent.class,
        eventType = "TEAM_LEAD_ASSIGNMENT_AUTO_REJECTED",
        mapper = TeamLeadAssignmentAutoRejectedIntegrationEventMapper.class
)
public record TeamLeadAssignmentAutoRejectedIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        String changeTitle,
        String clientCampusId,
        String ownerCampusId,
        String changeLeadId,
        UUID actionId,
        String actionKey,
        String actionTitle,
        String teamLeadId,
        String reason,
        Instant occurredOn
) {
}
