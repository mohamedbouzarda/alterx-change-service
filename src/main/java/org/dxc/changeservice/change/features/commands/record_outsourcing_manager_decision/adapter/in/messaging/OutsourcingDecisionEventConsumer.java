package org.dxc.changeservice.change.features.commands.record_outsourcing_manager_decision.adapter.in.messaging;

import jakarta.validation.Valid;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.features.commands.record_outsourcing_manager_decision.application.RecordOutsourcingManagerDecisionCommand;
import org.dxc.changeservice.change.features.commands.record_outsourcing_manager_decision.application.port.in.IRecordOutsourcingManagerDecisionHandler;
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
 * Inbound adapter that triggers the outsourcing decision event consumer use case.
 *
 * @author SAADEN Yassin
 */

@Component
public class OutsourcingDecisionEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(OutsourcingDecisionEventConsumer.class);

    private final IRecordOutsourcingManagerDecisionHandler handler;
    /**
     * Initializes OutsourcingDecisionEventConsumer with its required collaborators.
     *
     * @param handler handler
     */

    public OutsourcingDecisionEventConsumer(IRecordOutsourcingManagerDecisionHandler handler) {
        this.handler = handler;
    }
    /**
     * Consumes an outsourcing manager decision event.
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
            topics = "${app.kafka.topics.consumed.outsourcing-decision-recorded}",
            groupId = "${spring.kafka.consumer.group-id}",
            properties = {
                    "spring.json.value.default.type=org.dxc.changeservice.change.features.commands.record_outsourcing_manager_decision.adapter.in.messaging.OutsourcingManagerDecisionMessage"
            }
    )
    /**
     * Records the outsourcing manager decision from the consumed event.
     *
     * @param message message
     */
    @IdempotentConsumer(key = "'outsourcing-decision-' + #p0.eventId()")
    @Transactional
    public void onOutsourcingDecision(@Valid OutsourcingManagerDecisionMessage message) {
        log.info("Processing outsourcing decision eventId={} changeId={} decision={}",
                message.eventId(), message.changeId(), message.decision());

        handler.handle(new RecordOutsourcingManagerDecisionCommand(
                UUID.fromString(message.changeId()),
                ReviewDecision.valueOf(message.decision()),
                message.justification()));
    }
}
