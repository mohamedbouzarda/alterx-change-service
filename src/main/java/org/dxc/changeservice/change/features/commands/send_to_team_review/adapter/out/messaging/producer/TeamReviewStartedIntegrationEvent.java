package org.dxc.changeservice.change.features.commands.send_to_team_review.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.TeamReviewStartedEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.UUID;

/**
 * Consumed by: Notification Service (alert the Change Lead that team review has begun).
 * Previously missing — ChangeTeamReviewStartedEvent was incorrectly mapped to
 * ChangeStartedIntegrationEvent, conflating two distinct lifecycle events.
 */
@Builder
@PublishToOutbox(domainEvent = TeamReviewStartedEvent.class, eventType = "TEAM_REVIEW_STARTED")
/**
 * Outbound adapter supporting the team review started integration event feature.
 *
 * @author SAADEN Yassin
 */
public record TeamReviewStartedIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        String title,
        String changeLeadId,
        Instant occurredOn
) {
    public static TeamReviewStartedIntegrationEvent fromDomainEvent(TeamReviewStartedEvent teamReviewStartedEvent) {
        return TeamReviewStartedIntegrationEvent.builder()
                .eventId(teamReviewStartedEvent.getEventId())
                .changeId(UUID.fromString(teamReviewStartedEvent.getAggregateRootId().toString()))
                .changeKey(teamReviewStartedEvent.getChangeKey().value())
                .title(teamReviewStartedEvent.getTitle().value())
                .changeLeadId(teamReviewStartedEvent.getChangeLeadId().value())
                .occurredOn(teamReviewStartedEvent.getOccurredOn())
                .build();
    }
}
