package org.dxc.changeservice.platform.outbox.adapter.in.scheduler.messaging.producer;

import org.dxc.changeservice.platform.outbox.adapter.in.scheduler.messaging.producer.KafkaOutboxPublisherJob;
import org.dxc.changeservice.platform.outbox.domain.entities.OutboxEvent;
import org.dxc.changeservice.platform.config.KafkaTopicPropertiesConfig;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.AggregateId;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.EventType;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.OccurredOn;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.Payload;
import org.dxc.changeservice.platform.outbox.features.commands.mark_outbox_event_published.application.MarkOutboxEventPublishedCommand;
import org.dxc.changeservice.platform.outbox.features.commands.mark_outbox_event_published.application.port.in.IMarkOutboxEventPublishedHandler;
import org.dxc.changeservice.platform.outbox.features.queries.get_unpublished_events.application.GetUnpublishedEventsQuery;
import org.dxc.changeservice.platform.outbox.features.queries.get_unpublished_events.application.port.in.IGetUnpublishedEventsHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.mockito.ArgumentCaptor;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.Instant;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("KafkaOutboxPublisherJob messaging scheduler")
class KafkaOutboxPublisherJobTest {

    @Test
    void given_unpublished_event_when_relay_runs_then_event_is_sent_to_kafka_and_marked_published() {
        IMarkOutboxEventPublishedHandler markHandler = mock(IMarkOutboxEventPublishedHandler.class);
        IGetUnpublishedEventsHandler getHandler = mock(IGetUnpublishedEventsHandler.class);
        KafkaTemplate<String, String> kafkaTemplate = mock(KafkaTemplate.class);
        KafkaOutboxPublisherJob job = new KafkaOutboxPublisherJob(markHandler, getHandler, kafkaTemplate, topicProperties());
        UUID aggregateId = UUID.randomUUID();
        OutboxEvent event = outboxEvent("CHANGE_CREATED", aggregateId);
        when(getHandler.handle(any(GetUnpublishedEventsQuery.class))).thenReturn(List.of(event));
        when(kafkaTemplate.send(any(ProducerRecord.class)))
                .thenReturn(CompletableFuture.completedFuture(null));

        job.relay();

        ArgumentCaptor<MarkOutboxEventPublishedCommand> captor =
                ArgumentCaptor.forClass(MarkOutboxEventPublishedCommand.class);
        ArgumentCaptor<ProducerRecord<String, String>> recordCaptor =
                ArgumentCaptor.forClass(ProducerRecord.class);
        verify(kafkaTemplate).send(recordCaptor.capture());
        ProducerRecord<String, String> record = recordCaptor.getValue();
        assertThat(record.topic()).isEqualTo("change.created.v1");
        assertThat(record.key()).isEqualTo(aggregateId.toString());
        assertThat(record.value()).isEqualTo("{\"event\":\"created\"}");
        assertThat(new String(record.headers().lastHeader("eventType").value(), StandardCharsets.UTF_8))
                .isEqualTo("CHANGE_CREATED");
        verify(markHandler).handle(captor.capture());
        assertThat(captor.getValue().outboxEventId()).isEqualTo(event.getId());
    }

    @Test
    void given_query_failure_when_relay_runs_then_no_kafka_send_is_attempted() {
        IMarkOutboxEventPublishedHandler markHandler = mock(IMarkOutboxEventPublishedHandler.class);
        IGetUnpublishedEventsHandler getHandler = mock(IGetUnpublishedEventsHandler.class);
        KafkaTemplate<String, String> kafkaTemplate = mock(KafkaTemplate.class);
        KafkaOutboxPublisherJob job = new KafkaOutboxPublisherJob(markHandler, getHandler, kafkaTemplate, topicProperties());
        when(getHandler.handle(any(GetUnpublishedEventsQuery.class))).thenThrow(new RuntimeException("db down"));

        job.relay();

        verify(kafkaTemplate, never()).send(any(ProducerRecord.class));
        verify(markHandler, never()).handle(any());
    }

    @Test
    void given_publish_failure_when_relay_runs_then_failed_event_is_not_marked_published() {
        IMarkOutboxEventPublishedHandler markHandler = mock(IMarkOutboxEventPublishedHandler.class);
        IGetUnpublishedEventsHandler getHandler = mock(IGetUnpublishedEventsHandler.class);
        KafkaTemplate<String, String> kafkaTemplate = mock(KafkaTemplate.class);
        KafkaOutboxPublisherJob job = new KafkaOutboxPublisherJob(markHandler, getHandler, kafkaTemplate, topicProperties());
        UUID aggregateId = UUID.randomUUID();
        OutboxEvent event = outboxEvent("CHANGE_CREATED", aggregateId);
        CompletableFuture future = new CompletableFuture();
        future.completeExceptionally(new RuntimeException("kafka down"));
        when(getHandler.handle(any(GetUnpublishedEventsQuery.class))).thenReturn(List.of(event));
        when(kafkaTemplate.send(any(ProducerRecord.class))).thenReturn(future);

        job.relay();

        verify(markHandler, never()).handle(any());
    }

    @Test
    void given_publish_is_interrupted_when_relay_runs_then_interrupt_flag_is_restored_and_event_is_not_marked_published() {
        IMarkOutboxEventPublishedHandler markHandler = mock(IMarkOutboxEventPublishedHandler.class);
        IGetUnpublishedEventsHandler getHandler = mock(IGetUnpublishedEventsHandler.class);
        KafkaTemplate<String, String> kafkaTemplate = mock(KafkaTemplate.class);
        KafkaOutboxPublisherJob job = new KafkaOutboxPublisherJob(markHandler, getHandler, kafkaTemplate, topicProperties());
        OutboxEvent event = outboxEvent("CHANGE_CREATED", UUID.randomUUID());
        when(getHandler.handle(any(GetUnpublishedEventsQuery.class))).thenReturn(List.of(event));
        when(kafkaTemplate.send(any(ProducerRecord.class))).thenReturn(new InterruptedCompletableFuture<>());

        try {
            job.relay();

            assertThat(Thread.currentThread().isInterrupted()).isTrue();
            verify(markHandler, never()).handle(any());
        } finally {
            Thread.interrupted();
        }
    }

    private static OutboxEvent outboxEvent(String eventType, UUID aggregateId) {
        return OutboxEvent.create(
                UUID.randomUUID(),
                EventType.of(eventType),
                AggregateId.of(aggregateId),
                Payload.of("{\"event\":\"created\"}"),
                OccurredOn.of(Instant.parse("2026-05-25T08:00:00Z"))
        );
    }

    private static KafkaTopicPropertiesConfig topicProperties() {
        KafkaTopicPropertiesConfig properties = new KafkaTopicPropertiesConfig();
        properties.getOutboxEventTypes().put("CHANGE_CREATED", "change.created.v1");
        return properties;
    }

    private static final class InterruptedCompletableFuture<T> extends CompletableFuture<T> {
        @Override
        public T get() throws InterruptedException, ExecutionException {
            throw new InterruptedException("interrupted");
        }

        @Override
        public T get(long timeout, TimeUnit unit) throws InterruptedException, ExecutionException, TimeoutException {
            throw new InterruptedException("interrupted");
        }
    }
}
