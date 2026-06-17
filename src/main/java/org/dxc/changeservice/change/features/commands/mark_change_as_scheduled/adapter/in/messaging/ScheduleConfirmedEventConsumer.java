package org.dxc.changeservice.change.features.commands.mark_change_as_scheduled.adapter.in.messaging;

import jakarta.validation.Valid;
import org.dxc.changeservice.change.features.commands.mark_change_as_scheduled.application.MarkChangeAsScheduledCommand;
import org.dxc.changeservice.change.features.commands.mark_change_as_scheduled.application.port.in.IMarkChangeAsScheduledHandler;
import org.dxc.changeservice.idempotency.features.commands.try_mark_as_processed.adapter.in.IdempotentConsumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
/**
 * Inbound adapter that triggers the schedule confirmed event consumer use case.
 *
 * @author SAADEN Yassin
 */

@Component
public class ScheduleConfirmedEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(ScheduleConfirmedEventConsumer.class);

    private final IMarkChangeAsScheduledHandler handler;
    /**
     * Initializes ScheduleConfirmedEventConsumer with its required collaborators.
     *
     * @param handler handler
     */

    public ScheduleConfirmedEventConsumer(IMarkChangeAsScheduledHandler handler) {
        this.handler = handler;
    }
    /**
     * Consumes a scheduling confirmation event.
     *
     * @param message message
     */

    @RetryableTopic(
            attempts = "3",
            backoff = @Backoff(delay = 2000, multiplier = 2.0),
            topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE,
            dltTopicSuffix = ".dlt"
    )
    @KafkaListener(
            topics = "${app.kafka.topics.consumed.schedule-confirmed}",
            groupId = "${spring.kafka.consumer.group-id}",
            properties = {
                    "spring.json.value.default.type=org.dxc.changeservice.change.features.commands.mark_change_as_scheduled.adapter.in.messaging.ScheduleConfirmedMessage"
            }
    )
    /**
     * Marks the change as scheduled from the consumed event.
     *
     * @param message message
     */
    @IdempotentConsumer(key = "'schedule-confirmed-' + #p0.eventId()")
    @Transactional
    public void onScheduleConfirmed(@Valid ScheduleConfirmedMessage message) {
        log.info("Processing schedule confirmation eventId={} changeId={} scheduleId={}",
                message.eventId(), message.changeId(), message.scheduleId());

        handler.handle(new MarkChangeAsScheduledCommand(
                UUID.fromString(message.changeId()),
                message.scheduleId()));
    }
}
