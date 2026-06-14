package org.dxc.changeservice.outbox.adapter.in.scheduler.messaging.producer;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;

import org.dxc.changeservice.config.KafkaTopicProperties;
import org.dxc.changeservice.outbox.domain.entities.OutboxEvent;
import org.dxc.changeservice.outbox.features.commands.mark_outbox_event_published.application.MarkOutboxEventPublishedCommand;
import org.dxc.changeservice.outbox.features.commands.mark_outbox_event_published.application.port.in.IMarkOutboxEventPublishedHandler;
import org.dxc.changeservice.outbox.features.queries.get_unpublished_events.application.GetUnpublishedEventsQuery;
import org.dxc.changeservice.outbox.features.queries.get_unpublished_events.application.port.in.IGetUnpublishedEventsHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

/**
 * Outbox relay job — reads unpublished rows from outbox_events and sends them to Kafka.
 * <p>
 * WHY @SchedulerLock:
 * In a scaled deployment (multiple pods), all pods run this @Scheduled job.
 * Without the lock, the same outbox row is sent to Kafka by multiple pods
 * → duplicate messages → Notification Service sends duplicate emails.
 *
 * @SchedulerLock guarantees exactly ONE pod runs this at any given time.
 * lockAtMostFor = how long to hold the lock before it auto-expires (safety net if pod crashes)
 * lockAtLeastFor = minimum hold time, prevents rapid re-acquisition by same pod
 * <p>
 * Topic names are externalized under app.kafka.topics.outbox-event-types.
 */
@Component
public class KafkaOutboxPublisherJob {

    private static final Logger log = LoggerFactory.getLogger(KafkaOutboxPublisherJob.class);
    private static final int BATCH_SIZE = 100;

    private final IMarkOutboxEventPublishedHandler markOutboxEventPublishedHandler;
    private final IGetUnpublishedEventsHandler getUnpublishedEventsHandler;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final KafkaTopicProperties topicProperties;

    public KafkaOutboxPublisherJob(IMarkOutboxEventPublishedHandler markOutboxEventPublishedHandler,
                                   IGetUnpublishedEventsHandler getUnpublishedEventsHandler,
                                   KafkaTemplate<String, String> kafkaTemplate,
                                   KafkaTopicProperties topicProperties) {
        this.getUnpublishedEventsHandler = getUnpublishedEventsHandler;
        this.markOutboxEventPublishedHandler = markOutboxEventPublishedHandler;
        this.kafkaTemplate = kafkaTemplate;
        this.topicProperties = topicProperties;
    }

    @Scheduled(fixedDelayString = "${outbox.relay.delay-ms:5000}")
    @SchedulerLock(name = "KafkaOutboxPublisher",
            lockAtMostFor = "PT25S",
            lockAtLeastFor = "PT4S")
    @Transactional
    public void relay() {
        List<OutboxEvent> unpublished;
        try {
            unpublished = getUnpublishedEventsHandler.handle(new GetUnpublishedEventsQuery(BATCH_SIZE));
        } catch (Exception e) {
            log.error("KafkaOutboxPublisherJob: failed to query outbox — skipping cycle: {}",
                    e.getMessage(), e);
            return; // Do not let DB errors crash the scheduler thread
        }

        if (unpublished.isEmpty()) return;

        log.debug("KafkaOutboxPublisherJob: processing {} event(s)", unpublished.size());
        Instant batchStart = Instant.now();
        int published = 0;

        for (OutboxEvent event : unpublished) {
            try {
                String topic = topicProperties.topicForOutboxEventType(event.getEventType().value());

                kafkaTemplate.send(topic, event.getAggregateId().value().toString(), event.getPayload().value())
                        .get(); // synchronous — confirms delivery before marking published

                markOutboxEventPublishedHandler.handle(
                        new MarkOutboxEventPublishedCommand(event.getId())
                );
                published++;
                log.debug("Published [{}] for aggregateId={}", event.getEventType().value(), event.getAggregateId().value());

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("KafkaOutboxPublisherJob: interrupted while publishing event id={} type={}. "
                                + "Stopping batch — {} of {} events published this cycle.",
                        event.getId(), event.getEventType().value(), published, unpublished.size(), e);
                return;
            } catch (Exception e) {
                // Stop processing the batch on first failure.
                // Ordered delivery per aggregate must be preserved.
                // This event will be retried on the next poll cycle.
                log.error("KafkaOutboxPublisherJob: failed to publish event id={} type={}: {}. "
                                + "Stopping batch — {} of {} events published this cycle.",
                        event.getId(), event.getEventType().value(), e.getMessage(),
                        published, unpublished.size());
                return;
            }
        }

        log.info("KafkaOutboxPublisherJob: published {} event(s) in {}ms",
                published, Duration.between(batchStart, Instant.now()).toMillis());
    }
}
