package org.dxc.changeservice.change.features.commands.mark_change_as_scheduled.adapter.in.messaging;

import org.dxc.changeservice.change.features.commands.mark_change_as_scheduled.application.MarkChangeAsScheduledCommand;
import org.dxc.changeservice.change.features.commands.mark_change_as_scheduled.application.port.in.IMarkChangeAsScheduledHandler;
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

@Import(ScheduleConfirmedEventConsumer.class)
@EmbeddedKafka(partitions = 1, topics = ScheduleConfirmedEventConsumerKafkaIT.TOPIC)
@DisplayName("ScheduleConfirmedEventConsumer Kafka integration")
class ScheduleConfirmedEventConsumerKafkaIT extends KafkaAdapterTestSupport {

    static final String TOPIC = "scheduler.schedule-confirmed.v1";

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @MockitoBean
    private IMarkChangeAsScheduledHandler handler;

    @Test
    void given_schedule_confirmed_json_on_kafka_when_listener_receives_it_then_command_is_sent_to_handler() {
        UUID eventId = UUID.randomUUID();
        UUID changeId = UUID.randomUUID();
        String payload = """
                {
                  "eventId": "%s",
                  "changeId": "%s",
                  "scheduleId": "schedule-1",
                  "occurredOn": "2026-06-10T00:00:00Z"
                }
                """.formatted(eventId, changeId);

        kafkaTemplate.send(TOPIC, changeId.toString(), payload);

        ArgumentCaptor<MarkChangeAsScheduledCommand> captor =
                ArgumentCaptor.forClass(MarkChangeAsScheduledCommand.class);
        verify(handler, timeout(10000)).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().externalScheduleId()).isEqualTo("schedule-1");
    }
}
