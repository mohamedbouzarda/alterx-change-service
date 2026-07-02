package org.dxc.changeservice.change.features.commands.update_action.adapter.out.messaging.producer;

import org.dxc.changeservice.change.domain.events.ActionReviewReopenedEvent;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Action review reopened integration event")
class ActionReviewReopenedIntegrationEventTest {

    @Test
    void given_action_review_reopened_when_mapped_then_public_contract_is_preserved() {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        Instant occurredOn = Instant.parse("2026-07-01T12:00:00Z");
        ActionReviewReopenedEvent domainEvent = new ActionReviewReopenedEvent(
                changeId,
                ChangeKey.of("CHG-202607-0001"),
                actionId,
                List.of(TeamLeadId.of("team-lead-1")),
                occurredOn);

        ActionReviewReopenedIntegrationEvent event =
                ActionReviewReopenedIntegrationEvent.fromDomainEvent(domainEvent);

        assertThat(event.changeId()).isEqualTo(changeId);
        assertThat(event.changeKey()).isEqualTo("CHG-202607-0001");
        assertThat(event.actionId()).isEqualTo(actionId);
        assertThat(event.pendingTeamLeadIds()).containsExactly("team-lead-1");
        assertThat(event.occurredOn()).isEqualTo(occurredOn);
    }

    @Test
    void given_integration_event_when_annotation_is_inspected_then_outbox_mapping_is_declared() {
        PublishToOutbox annotation =
                ActionReviewReopenedIntegrationEvent.class.getAnnotation(PublishToOutbox.class);

        assertThat(annotation).isNotNull();
        assertThat(annotation.domainEvent()).isEqualTo(ActionReviewReopenedEvent.class);
        assertThat(annotation.eventType()).isEqualTo("ACTION_REVIEW_REOPENED");
    }
}
