package org.dxc.changeservice.change.features.commands.send_to_team_review.adapter.out.messaging.producer;

import lombok.Builder;
import org.dxc.changeservice.change.domain.events.TeamReviewStartedEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;

import java.time.Instant;
import java.util.UUID;
/**
 * Integration event payload for team review started.
 *
 * @param eventId integration event identifier
 * @param changeId change aggregate identifier
 * @param changeKey change business key
 * @param title title text
 * @param changeLeadId Change Lead identifier
 * @param occurredOn event occurrence timestamp
 * @author SAADEN Yassin
 */

@Builder
@PublishToOutbox(domainEvent = TeamReviewStartedEvent.class, eventType = "TEAM_REVIEW_STARTED")
public record TeamReviewStartedIntegrationEvent(
        UUID eventId,
        UUID changeId,
        String changeKey,
        String title,
        String changeLeadId,
        Instant occurredOn
) {
    /**
     * Creates the integration event from the domain event.
     *
     * @param teamReviewStartedEvent team review started event value
     * @return predicate built from the filter
     */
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
