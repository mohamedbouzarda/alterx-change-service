package org.dxc.changeservice.change.features.commands.start_change_execution.adapter.in.messaging.consumer;

import jakarta.validation.Valid;
import org.dxc.changeservice.change.features.commands.start_change_execution.application.StartChangeExecutionCommand;
import org.dxc.changeservice.change.features.commands.start_change_execution.application.port.in.IStartChangeExecution;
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
 * Inbound adapter that triggers the change execution started event consumer use case.
 *
 * @author SAADEN Yassin
 */

@Component
public class ChangeExecutionStartedEventConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(ChangeExecutionStartedEventConsumer.class);

    private final IStartChangeExecution handler;
    /**
     * Initializes ChangeExecutionStartedEventConsumer with its required collaborators.
     *
     * @param handler handler
     */

    public ChangeExecutionStartedEventConsumer(IStartChangeExecution handler) {
        this.handler = handler;
    }
    /**
     * Consumes a scheduling event that starts change execution.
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
            topics = "${app.kafka.topics.consumed.execution-started}",
            groupId = "${spring.kafka.consumer.group-id}",
            properties = {
                    "spring.json.value.default.type=org.dxc.changeservice.change.features.commands.start_change_execution.adapter.in.messaging.consumer.ChangeExecutionStartedMessage"
            }
    )
    /**
     * Starts change execution from the consumed scheduling event.
     *
     * @param message message
     */
    @IdempotentConsumer(key = "'execution-started-' + #p0.eventId()")
    @Transactional
    public void onExecutionStarted(@Valid ChangeExecutionStartedMessage message) {
        log.info("Processing execution start eventId={} changeId={}", message.eventId(), message.changeId());

        handler.handle(new StartChangeExecutionCommand(UUID.fromString(message.changeId())));
    }
}
