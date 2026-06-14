package org.dxc.changeservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.HashMap;
import java.util.Map;
/**
 * Contract for kafka topic properties.
 */
@ConfigurationProperties(prefix = "app.kafka.topics")
public class KafkaTopicProperties {
    private final Map<String, String> produced = new HashMap<>();
    private final Map<String, String> consumed = new HashMap<>();
    private final Map<String, String> outboxEventTypes = new HashMap<>();
    /**
     * Returns the produced.
     *
     * @return produced value
     */

    public Map<String, String> getProduced() {
        return produced;
    }

    /**
     * Returns the consumed.
     *
     * @return consumed value
     */
    public Map<String, String> getConsumed() {
        return consumed;
    }

    /**
     * Returns the outbox event types.
     *
     * @return outbox event types value
     */
    public Map<String, String> getOutboxEventTypes() {
        return outboxEventTypes;
    }

    /**
     * Resolves the Kafka topic configured for an outbox event type.
     *
     * @param eventType event type value
     * @return mapped value
     */
    public String topicForOutboxEventType(String eventType) {
        String topic = outboxEventTypes.get(eventType);
        if (topic == null || topic.isBlank()) {
            throw new IllegalArgumentException("No Kafka topic configured for outbox event type: " + eventType);
        }
        return topic;
    }
}
