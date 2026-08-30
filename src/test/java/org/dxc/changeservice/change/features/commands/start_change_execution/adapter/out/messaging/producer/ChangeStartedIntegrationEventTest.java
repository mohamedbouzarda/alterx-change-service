package org.dxc.changeservice.change.features.commands.start_change_execution.adapter.out.messaging.producer;

import org.dxc.changeservice.change.domain.events.ChangeStartedEvent;
import org.dxc.changeservice.change.domain.valueobjects.CampusId;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.CHANGE_ID;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.CHANGE_KEY;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.CHANGE_LEAD_ID;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.OCCURRED_ON;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.TITLE;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.TEAM_LEAD_ID;
import java.util.List;

@DisplayName("ChangeStartedIntegrationEvent outbound adapter")
class ChangeStartedIntegrationEventTest {

    @Test
    void given_change_started_domain_event_when_mapped_then_public_integration_contract_is_preserved() {
        ChangeStartedEvent domainEvent = new ChangeStartedEvent(
                CHANGE_ID, CHANGE_KEY, TITLE, CampusId.of("campus-1"), CampusId.of("owner-campus-1"),
                CHANGE_LEAD_ID, List.of(TEAM_LEAD_ID), OCCURRED_ON);

        ChangeStartedIntegrationEvent event = new ChangeStartedIntegrationEventMapper().map(domainEvent);

        assertThat(event.eventId()).isEqualTo(domainEvent.getEventId());
        assertThat(event.changeId()).isEqualTo(CHANGE_ID);
        assertThat(event.changeKey()).isEqualTo(CHANGE_KEY.value());
        assertThat(event.title()).isEqualTo(TITLE.value());
        assertThat(event.clientCampusId()).isEqualTo("campus-1");
        assertThat(event.ownerCampusId()).isEqualTo("owner-campus-1");
        assertThat(event.changeLeadId()).isEqualTo(CHANGE_LEAD_ID.value());
        assertThat(event.teamLeadIds()).containsExactly(TEAM_LEAD_ID.value());
        assertThat(event.occurredOn()).isEqualTo(OCCURRED_ON);
    }

    @Test
    void given_integration_event_type_when_checked_then_outbox_annotation_targets_matching_domain_event() {
        PublishToOutbox annotation = ChangeStartedIntegrationEvent.class.getAnnotation(PublishToOutbox.class);

        assertThat(annotation).isNotNull();
        assertThat(annotation.domainEvent()).isEqualTo(ChangeStartedEvent.class);
    }
}
