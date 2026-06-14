package org.dxc.changeservice.change.features.commands.record_supplier_manager_decision.adapter.out.messaging.producer;

import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.domain.events.SupplierManagerDecisionRecordedEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in.PublishToOutbox;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.CHANGE_ID;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.CHANGE_KEY;
import static org.dxc.changeservice.change.features.commands.ChangeIntegrationEventTestFixtures.OCCURRED_ON;

@DisplayName("SupplierManagerDecisionRecordedIntegrationEvent outbound adapter")
class SupplierManagerDecisionRecordedIntegrationEventTest {

    @Test
    void given_supplier_decision_domain_event_when_mapped_then_public_integration_contract_is_preserved() {
        SupplierManagerDecisionRecordedEvent domainEvent = new SupplierManagerDecisionRecordedEvent(
                CHANGE_ID, CHANGE_KEY, ReviewDecision.APPROVED, "Approved", OCCURRED_ON);

        SupplierManagerDecisionRecordedIntegrationEvent event =
                SupplierManagerDecisionRecordedIntegrationEvent.fromDomainEvent(domainEvent);

        assertThat(event.eventId()).isEqualTo(domainEvent.getEventId());
        assertThat(event.changeId()).isEqualTo(CHANGE_ID);
        assertThat(event.changeKey()).isEqualTo(CHANGE_KEY.value());
        assertThat(event.decision()).isEqualTo(ReviewDecision.APPROVED.name());
        assertThat(event.justification()).isEqualTo("Approved");
        assertThat(event.occurredOn()).isEqualTo(OCCURRED_ON);
    }

    @Test
    void given_integration_event_type_when_checked_then_outbox_annotation_targets_matching_domain_event() {
        PublishToOutbox annotation = SupplierManagerDecisionRecordedIntegrationEvent.class.getAnnotation(PublishToOutbox.class);

        assertThat(annotation).isNotNull();
        assertThat(annotation.domainEvent()).isEqualTo(SupplierManagerDecisionRecordedEvent.class);
    }
}
