package org.dxc.changeservice.change.features.commands.record_outsourcing_manager_decision.adapter.in.messaging;

import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.features.commands.record_outsourcing_manager_decision.application.RecordOutsourcingManagerDecisionCommand;
import org.dxc.changeservice.change.features.commands.record_outsourcing_manager_decision.application.port.in.IRecordOutsourcingManagerDecisionHandler;
import org.dxc.changeservice.testsupport.KafkaAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

@Import(OutsourcingDecisionEventConsumer.class)
@EmbeddedKafka(partitions = 1, topics = OutsourcingDecisionEventConsumerKafkaIT.TOPIC)
@DisplayName("OutsourcingDecisionEventConsumer Kafka integration")
class OutsourcingDecisionEventConsumerKafkaIT extends KafkaAdapterTestSupport {

    static final String TOPIC = "review.outsourcing-decision-recorded.v1";

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @MockitoBean
    private IRecordOutsourcingManagerDecisionHandler handler;

    @Test
    void given_outsourcing_decision_json_on_kafka_when_listener_receives_it_then_command_is_sent_to_handler() {
        UUID eventId = UUID.randomUUID();
        UUID changeId = UUID.randomUUID();
        String payload = """
                {
                  "eventId": "%s",
                  "changeId": "%s",
                  "decision": "APPROVED",
                  "justification": "Business approval granted"
                }
                """.formatted(eventId, changeId);

        kafkaTemplate.send(TOPIC, changeId.toString(), payload);

        ArgumentCaptor<RecordOutsourcingManagerDecisionCommand> captor =
                ArgumentCaptor.forClass(RecordOutsourcingManagerDecisionCommand.class);
        verify(handler, timeout(10000)).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().decision()).isEqualTo(ReviewDecision.APPROVED);
        assertThat(captor.getValue().justification()).isEqualTo("Business approval granted");
    }
}
