package org.dxc.changeservice.change.features.commands.start_change_execution.adapter.in.messaging.consumer;

import org.dxc.changeservice.change.features.commands.start_change_execution.application.StartChangeExecutionCommand;
import org.dxc.changeservice.change.features.commands.start_change_execution.application.port.in.IStartChangeExecution;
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

@Import(ChangeExecutionStartedEventConsumer.class)
@EmbeddedKafka(partitions = 1, topics = ChangeExecutionStartedEventConsumerKafkaIT.TOPIC)
@DisplayName("ChangeExecutionStartedEventConsumer Kafka integration")
class ChangeExecutionStartedEventConsumerKafkaIT extends KafkaAdapterTestSupport {

    static final String TOPIC = "scheduler.execution-started.v1";

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @MockitoBean
    private IStartChangeExecution handler;

    @Test
    void given_execution_started_json_on_kafka_when_listener_receives_it_then_command_is_sent_to_handler() {
        UUID eventId = UUID.randomUUID();
        UUID changeId = UUID.randomUUID();
        String payload = """
                {
                  "eventId": "%s",
                  "changeId": "%s",
                  "occurredOn": "2026-06-10T00:00:00Z"
                }
                """.formatted(eventId, changeId);

        kafkaTemplate.send(TOPIC, changeId.toString(), payload);

        ArgumentCaptor<StartChangeExecutionCommand> captor =
                ArgumentCaptor.forClass(StartChangeExecutionCommand.class);
        verify(handler, timeout(10000)).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
    }
}
