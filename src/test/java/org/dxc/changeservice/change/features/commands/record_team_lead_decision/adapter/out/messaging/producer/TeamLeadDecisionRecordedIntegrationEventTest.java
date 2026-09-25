package org.dxc.changeservice.change.features.commands.record_team_lead_decision.adapter.out.messaging.producer;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.domain.events.TeamLeadDecisionRecordedEvent;
import org.dxc.changeservice.change.domain.valueobjects.CampusId;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.ACTION_ID;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.ACTION_KEY;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.CHANGE_ID;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.CHANGE_KEY;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.CHANGE_LEAD_ID;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.OCCURRED_ON;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.TEAM_LEAD_ID;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.TITLE;

@DisplayName("TeamLeadDecisionRecordedIntegrationEvent outbound adapter")
class TeamLeadDecisionRecordedIntegrationEventTest {

    @Test
    void given_team_lead_decision_domain_event_when_mapped_then_public_integration_contract_is_preserved() {
        UUID assignmentId = UUID.randomUUID();
        TeamLeadDecisionRecordedEvent domainEvent = new TeamLeadDecisionRecordedEvent(
                CHANGE_ID,
                CHANGE_KEY,
                TITLE,
                CampusId.of("campus-1"),
                CampusId.of("owner-campus-1"),
                CHANGE_LEAD_ID,
                ACTION_ID,
                ACTION_KEY,
                TITLE,
                assignmentId,
                ActionStatus.IN_REVIEW,
                TEAM_LEAD_ID,
                ReviewDecision.APPROVED,
                "Ready for execution",
                OCCURRED_ON);

        TeamLeadDecisionRecordedIntegrationEvent event =
                new TeamLeadDecisionRecordedIntegrationEventMapper().map(domainEvent);

        assertThat(event.eventId()).isEqualTo(domainEvent.getEventId());
        assertThat(event.changeId()).isEqualTo(CHANGE_ID);
        assertThat(event.changeKey()).isEqualTo(CHANGE_KEY.value());
        assertThat(event.changeTitle()).isEqualTo(TITLE.value());
        assertThat(event.clientCampusId()).isEqualTo("campus-1");
        assertThat(event.ownerCampusId()).isEqualTo("owner-campus-1");
        assertThat(event.changeLeadId()).isEqualTo(CHANGE_LEAD_ID.value());
        assertThat(event.actionId()).isEqualTo(ACTION_ID);
        assertThat(event.actionKey()).isEqualTo(ACTION_KEY.value());
        assertThat(event.actionTitle()).isEqualTo(TITLE.value());
        assertThat(event.assignmentId()).isEqualTo(assignmentId);
        assertThat(event.resultingActionStatus()).isEqualTo("IN_REVIEW");
        assertThat(event.teamLeadId()).isEqualTo(TEAM_LEAD_ID.value());
        assertThat(event.decision()).isEqualTo(ReviewDecision.APPROVED.name());
        assertThat(event.justification()).isEqualTo("Ready for execution");
        assertThat(event.occurredOn()).isEqualTo(OCCURRED_ON);
    }

    @Test
    void given_integration_event_type_when_checked_then_outbox_annotation_targets_matching_domain_event() {
        PublishToOutbox annotation =
                TeamLeadDecisionRecordedIntegrationEvent.class.getAnnotation(PublishToOutbox.class);

        assertThat(annotation).isNotNull();
        assertThat(annotation.domainEvent()).isEqualTo(TeamLeadDecisionRecordedEvent.class);
        assertThat(annotation.eventType()).isEqualTo("TEAM_LEAD_DECISION_RECORDED");
    }
}
