package org.dxc.changeservice.change.features.commands.record_outsourcing_manager_decision.adapter.in.messaging;

import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.features.commands.record_outsourcing_manager_decision.application.RecordOutsourcingManagerDecisionCommand;
import org.dxc.changeservice.change.features.commands.record_outsourcing_manager_decision.application.port.in.IRecordOutsourcingManagerDecisionHandler;
import org.dxc.changeservice.platform.idempotency.features.commands.try_mark_as_processed.adapter.in.IdempotentConsumer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

@DisplayName("OutsourcingDecisionEventConsumer messaging adapter")
class OutsourcingDecisionEventConsumerTest {

    @Test
    void given_outsourcing_decision_message_when_consumed_then_record_decision_command_is_sent() {
        IRecordOutsourcingManagerDecisionHandler handler = mock(IRecordOutsourcingManagerDecisionHandler.class);
        OutsourcingDecisionEventConsumer consumer = new OutsourcingDecisionEventConsumer(handler);
        UUID eventId = UUID.randomUUID();
        UUID changeId = UUID.randomUUID();

        consumer.onOutsourcingDecision(new OutsourcingManagerDecisionMessage(
                eventId.toString(),
                changeId.toString(),
                "APPROVED",
                "Business approval granted"
        ));

        ArgumentCaptor<RecordOutsourcingManagerDecisionCommand> captor =
                ArgumentCaptor.forClass(RecordOutsourcingManagerDecisionCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().decision()).isEqualTo(ReviewDecision.APPROVED);
        assertThat(captor.getValue().justification()).isEqualTo("Business approval granted");
    }

    @Test
    void given_outsourcing_decision_consumer_when_idempotency_key_is_checked_then_event_id_is_used() throws Exception {
        IdempotentConsumer idempotentConsumer = OutsourcingDecisionEventConsumer.class
                .getMethod("onOutsourcingDecision", OutsourcingManagerDecisionMessage.class)
                .getAnnotation(IdempotentConsumer.class);

        assertThat(idempotentConsumer.key()).isEqualTo("'outsourcing-decision-' + #p0.eventId()");
    }
}
