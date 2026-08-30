package org.dxc.changeservice.change.features.commands.cancel_change.adapter.out.messaging.producer;

import org.dxc.changeservice.change.domain.events.ChangeCancelledEvent;
import org.dxc.changeservice.change.domain.valueobjects.CampusId;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Title;
import java.util.List;
import org.dxc.changeservice.platform.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.CHANGE_ID;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.CHANGE_KEY;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.CHANGE_LEAD_ID;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.OCCURRED_ON;

@DisplayName("ChangeCancelledIntegrationEvent outbound adapter")
class ChangeCancelledIntegrationEventTest {

    @Test
    void given_change_cancelled_domain_event_when_mapped_then_public_integration_contract_is_preserved() {
        ChangeCancelledEvent domainEvent = new ChangeCancelledEvent(
                CHANGE_ID, CHANGE_KEY, CampusId.of("campus-1"),
                CampusId.of("owner-campus-1"),
                Title.of("Cancelled change"), CHANGE_LEAD_ID,
                List.of(TeamLeadId.of("team-lead-1")), OCCURRED_ON);

        ChangeCancelledIntegrationEvent event = new ChangeCancelledIntegrationEventMapper().map(domainEvent);

        assertThat(event.eventId()).isEqualTo(domainEvent.getEventId());
        assertThat(event.changeId()).isEqualTo(CHANGE_ID);
        assertThat(event.changeKey()).isEqualTo(CHANGE_KEY.value());
        assertThat(event.clientCampusId()).isEqualTo("campus-1");
        assertThat(event.ownerCampusId()).isEqualTo("owner-campus-1");
        assertThat(event.changeTitle()).isEqualTo("Cancelled change");
        assertThat(event.cancelledByChangeLeadId()).isEqualTo(CHANGE_LEAD_ID.value());
        assertThat(event.teamLeadIds()).containsExactly("team-lead-1");
        assertThat(event.occurredOn()).isEqualTo(OCCURRED_ON);
    }

    @Test
    void given_integration_event_type_when_checked_then_outbox_annotation_targets_matching_domain_event() {
        PublishToOutbox annotation = ChangeCancelledIntegrationEvent.class.getAnnotation(PublishToOutbox.class);

        assertThat(annotation).isNotNull();
        assertThat(annotation.domainEvent()).isEqualTo(ChangeCancelledEvent.class);
    }
}
