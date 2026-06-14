package org.dxc.changeservice.change.features.commands.record_supplier_manager_decision.adapter.in.messaging;

import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.features.commands.record_supplier_manager_decision.application.RecordSupplierManagerDecisionCommand;
import org.dxc.changeservice.change.features.commands.record_supplier_manager_decision.application.port.in.IRecordSupplierManagerDecisionHandler;
import org.dxc.changeservice.idempotency.features.commands.try_mark_as_processed.adapter.in.IdempotentConsumer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

@DisplayName("SupplierDecisionEventConsumer messaging adapter")
class SupplierDecisionEventConsumerTest {

    @Test
    void given_supplier_decision_message_when_consumed_then_record_decision_command_is_sent() {
        IRecordSupplierManagerDecisionHandler handler = mock(IRecordSupplierManagerDecisionHandler.class);
        SupplierDecisionEventConsumer consumer = new SupplierDecisionEventConsumer(handler);
        UUID eventId = UUID.randomUUID();
        UUID changeId = UUID.randomUUID();

        consumer.onSupplierDecision(new SupplierManagerDecisionMessage(
                eventId.toString(),
                changeId.toString(),
                "APPROVED",
                "Business approval granted"
        ));

        ArgumentCaptor<RecordSupplierManagerDecisionCommand> captor =
                ArgumentCaptor.forClass(RecordSupplierManagerDecisionCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().decision()).isEqualTo(ReviewDecision.APPROVED);
        assertThat(captor.getValue().justification()).isEqualTo("Business approval granted");
    }

    @Test
    void given_supplier_decision_consumer_when_idempotency_key_is_checked_then_event_id_is_used() throws Exception {
        IdempotentConsumer idempotentConsumer = SupplierDecisionEventConsumer.class
                .getMethod("onSupplierDecision", SupplierManagerDecisionMessage.class)
                .getAnnotation(IdempotentConsumer.class);

        assertThat(idempotentConsumer.key()).isEqualTo("'supplier-decision-' + #p0.eventId()");
    }
}
