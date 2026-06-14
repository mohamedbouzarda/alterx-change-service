package org.dxc.changeservice.change.features.commands.create_change.adapter.out.messaging.producer;

import org.dxc.changeservice.change.domain.events.ChangeCreatedEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.CHANGE_ID;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.CHANGE_KEY;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.CHANGE_LEAD_ID;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.IMPACT_LEVEL;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.OCCURRED_ON;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.PROBABILITY;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.RISK_LEVEL;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.RISK_SCORE;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.TITLE;

@DisplayName("ChangeCreatedIntegrationEvent outbound adapter")
class ChangeCreatedIntegrationEventTest {

    @Test
    void given_change_created_domain_event_when_mapped_then_public_integration_contract_is_preserved() {
        ChangeCreatedEvent domainEvent = new ChangeCreatedEvent(
                CHANGE_ID, CHANGE_KEY, TITLE, CHANGE_LEAD_ID, RISK_LEVEL, RISK_SCORE, PROBABILITY, IMPACT_LEVEL, OCCURRED_ON);

        ChangeCreatedIntegrationEvent event = ChangeCreatedIntegrationEvent.fromDomainEvent(domainEvent);

        assertThat(event.eventId()).isEqualTo(domainEvent.getEventId());
        assertThat(event.changeId()).isEqualTo(CHANGE_ID);
        assertThat(event.changeKey()).isEqualTo(CHANGE_KEY.value());
        assertThat(event.title()).isEqualTo(TITLE.value());
        assertThat(event.changeLeadId()).isEqualTo(CHANGE_LEAD_ID.value());
        assertThat(event.riskLevel()).isEqualTo(RISK_LEVEL.name());
        assertThat(event.riskScore()).isEqualTo(RISK_SCORE);
        assertThat(event.probability()).isEqualTo(PROBABILITY.name());
        assertThat(event.impactLevel()).isEqualTo(IMPACT_LEVEL.name());
        assertThat(event.occurredOn()).isEqualTo(OCCURRED_ON);
    }

    @Test
    void given_integration_event_type_when_checked_then_outbox_annotation_targets_matching_domain_event() {
        PublishToOutbox annotation = ChangeCreatedIntegrationEvent.class.getAnnotation(PublishToOutbox.class);

        assertThat(annotation).isNotNull();
        assertThat(annotation.domainEvent()).isEqualTo(ChangeCreatedEvent.class);
    }
}
