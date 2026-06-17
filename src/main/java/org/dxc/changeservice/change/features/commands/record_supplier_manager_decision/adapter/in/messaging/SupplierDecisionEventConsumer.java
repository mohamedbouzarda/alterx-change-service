package org.dxc.changeservice.change.features.commands.record_supplier_manager_decision.adapter.in.messaging;

import jakarta.validation.Valid;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.features.commands.record_supplier_manager_decision.application.RecordSupplierManagerDecisionCommand;
import org.dxc.changeservice.change.features.commands.record_supplier_manager_decision.application.port.in.IRecordSupplierManagerDecisionHandler;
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
 * Inbound adapter that triggers the supplier decision event consumer use case.
 *
 * @author SAADEN Yassin
 */

@Component
public class SupplierDecisionEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(SupplierDecisionEventConsumer.class);

    private final IRecordSupplierManagerDecisionHandler handler;
    /**
     * Initializes SupplierDecisionEventConsumer with its required collaborators.
     *
     * @param handler handler
     */

    public SupplierDecisionEventConsumer(IRecordSupplierManagerDecisionHandler handler) {
        this.handler = handler;
    }
    /**
     * Consumes a supplier manager decision event.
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
            topics = "${app.kafka.topics.consumed.supplier-decision-recorded}",
            groupId = "${spring.kafka.consumer.group-id}",
            properties = {
                    "spring.json.value.default.type=org.dxc.changeservice.change.features.commands.record_supplier_manager_decision.adapter.in.messaging.SupplierManagerDecisionMessage"
            }
    )
    /**
     * Records the supplier manager decision from the consumed event.
     *
     * @param message message
     */
    @IdempotentConsumer(key = "'supplier-decision-' + #p0.eventId()")
    @Transactional
    public void onSupplierDecision(@Valid SupplierManagerDecisionMessage message) {
        log.info("Processing supplier decision eventId={} changeId={} decision={}",
                message.eventId(), message.changeId(), message.decision());

        handler.handle(new RecordSupplierManagerDecisionCommand(
                UUID.fromString(message.changeId()),
                ReviewDecision.valueOf(message.decision()),
                message.justification()));
    }
}
