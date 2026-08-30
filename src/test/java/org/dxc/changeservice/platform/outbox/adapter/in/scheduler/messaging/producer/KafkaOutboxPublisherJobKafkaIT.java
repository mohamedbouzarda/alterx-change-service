package org.dxc.changeservice.platform.outbox.adapter.in.scheduler.messaging.producer;

import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.dxc.changeservice.platform.config.KafkaTopicPropertiesConfig;
import org.dxc.changeservice.platform.outbox.adapter.in.scheduler.messaging.producer.KafkaOutboxPublisherJob;
import org.dxc.changeservice.platform.outbox.domain.entities.OutboxEvent;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.AggregateId;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.EventType;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.OccurredOn;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.Payload;
import org.dxc.changeservice.platform.outbox.features.commands.mark_outbox_event_published.application.MarkOutboxEventPublishedCommand;
import org.dxc.changeservice.platform.outbox.features.commands.mark_outbox_event_published.application.port.in.IMarkOutboxEventPublishedHandler;
import org.dxc.changeservice.platform.outbox.features.queries.get_unpublished_events.application.GetUnpublishedEventsQuery;
import org.dxc.changeservice.platform.outbox.features.queries.get_unpublished_events.application.port.in.IGetUnpublishedEventsHandler;
import org.dxc.changeservice.testsupport.KafkaAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;

import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@EmbeddedKafka(partitions = 1, topics = KafkaOutboxPublisherJobKafkaIT.TOPIC)
@DisplayName("KafkaOutboxPublisherJob Kafka integration")
class KafkaOutboxPublisherJobKafkaIT extends KafkaAdapterTestSupport {

    static final String TOPIC = "change.created.v1";

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Value("${spring.embedded.kafka.brokers}")
    private String bootstrapServers;

    @Test
    void given_unpublished_outbox_event_when_relay_runs_then_message_is_written_to_kafka_topic() {
        IMarkOutboxEventPublishedHandler markHandler = mock(IMarkOutboxEventPublishedHandler.class);
        IGetUnpublishedEventsHandler getHandler = mock(IGetUnpublishedEventsHandler.class);
        KafkaOutboxPublisherJob job = new KafkaOutboxPublisherJob(markHandler, getHandler, kafkaTemplate, topicProperties());
        UUID aggregateId = UUID.randomUUID();
        OutboxEvent event = outboxEvent(aggregateId);
        when(getHandler.handle(any(GetUnpublishedEventsQuery.class))).thenReturn(List.of(event));

        try (Consumer<String, String> consumer = createConsumer()) {
            consumer.subscribe(Collections.singleton(TOPIC));

            job.relay();

            ConsumerRecord<String, String> record =
                    KafkaTestUtils.getSingleRecord(consumer, TOPIC, Duration.ofSeconds(10));
            assertThat(record.key()).isEqualTo(aggregateId.toString());
            assertThat(record.value()).isEqualTo("{\"event\":\"created\"}");
        }

        ArgumentCaptor<MarkOutboxEventPublishedCommand> captor =
                ArgumentCaptor.forClass(MarkOutboxEventPublishedCommand.class);
        verify(markHandler).handle(captor.capture());
        assertThat(captor.getValue().outboxEventId()).isEqualTo(event.getId());
    }

    private Consumer<String, String> createConsumer() {
        var props = KafkaTestUtils.consumerProps(
                bootstrapServers,
                "outbox-publisher-it-" + UUID.randomUUID(),
                "true"
        );
        return new DefaultKafkaConsumerFactory<>(
                props,
                new StringDeserializer(),
                new StringDeserializer()
        ).createConsumer();
    }

    private static OutboxEvent outboxEvent(UUID aggregateId) {
        return OutboxEvent.create(
                UUID.randomUUID(),
                EventType.of("CHANGE_CREATED"),
                AggregateId.of(aggregateId),
                Payload.of("{\"event\":\"created\"}"),
                OccurredOn.of(Instant.parse("2026-05-25T08:00:00Z"))
        );
    }

    private static KafkaTopicPropertiesConfig topicProperties() {
        KafkaTopicPropertiesConfig properties = new KafkaTopicPropertiesConfig();
        properties.getOutboxEventTypes().put("CHANGE_CREATED", TOPIC);
        return properties;
    }
}
