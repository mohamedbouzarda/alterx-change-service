package org.dxc.changeservice.platform.config;

import org.apache.kafka.clients.producer.ProducerConfig;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.serializer.JsonSerializer;
import org.springframework.util.backoff.FixedBackOff;

import java.util.Map;

/**
 * Configures Kafka producers for the transactional outbox relay and consumers for inbound integration
 * events. Connection and serializer settings remain owned by Spring Boot's {@link KafkaProperties};
 * this class supplies the service-specific acknowledgement and bounded retry policy.
 */
@Configuration
@EnableConfigurationProperties({KafkaProperties.class, KafkaTopicPropertiesConfig.class})
public class KafkaConfig {

    private final KafkaProperties kafkaProperties;

    public KafkaConfig(KafkaProperties kafkaProperties) {
        this.kafkaProperties = kafkaProperties;
    }

    /**
     * Creates the Kafka producer factory used by the outbox relay.
     *
     * @return a producer factory built from the configured Spring Boot Kafka properties
     */
    @Bean
    public ProducerFactory<String, String> producerFactory() {
        return new DefaultKafkaProducerFactory<>(kafkaProperties.buildProducerProperties());
    }

    /**
     * Creates the Kafka template used to publish integration events.
     *
     * @return the template used by the outbox publisher to send integration events
     */
    @Bean
    public KafkaTemplate<String, String> kafkaTemplate() {
        KafkaTemplate<String, String> kafkaTemplate = new KafkaTemplate<>(producerFactory());
        kafkaTemplate.setObservationEnabled(kafkaProperties.getTemplate().isObservationEnabled());
        return kafkaTemplate;
    }

    /**
     * Creates the Kafka template used by {@code @RetryableTopic} to republish a failed inbound record to its
     * retry and dead-letter topics. The record value is the already-deserialized message object, so it must be
     * written back as JSON; the outbox template only writes strings and would fail with a serialization error,
     * leaving the failed record stuck in an endless redelivery loop.
     *
     * @return the template used to publish failed inbound records to retry and dead-letter topics
     */
    @Bean
    public KafkaTemplate<String, Object> retryKafkaTemplate() {
        Map<String, Object> properties = kafkaProperties.buildProducerProperties();
        properties.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        properties.put(JsonSerializer.ADD_TYPE_INFO_HEADERS, false);
        return new KafkaTemplate<>(new DefaultKafkaProducerFactory<>(properties));
    }

    /**
     * Creates the Kafka consumer factory used by inbound adapters.
     *
     * @return a consumer factory built from the configured Spring Boot Kafka properties
     */
    @Bean
    public ConsumerFactory<String, Object> consumerFactory() {
        return new DefaultKafkaConsumerFactory<>(kafkaProperties.buildConsumerProperties());
    }

    /**
     * Creates the Kafka listener container factory for validated consumers.
     *
     * @return the listener factory used by inbound Kafka adapters
     */
    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, Object> kafkaListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, Object> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory());
        ContainerProperties.AckMode ackMode = kafkaProperties.getListener().getAckMode();
        factory.getContainerProperties().setAckMode(
                ackMode == null ? ContainerProperties.AckMode.RECORD : ackMode);
        factory.getContainerProperties().setMissingTopicsFatal(
                kafkaProperties.getListener().isMissingTopicsFatal());
        factory.getContainerProperties().setObservationEnabled(
                kafkaProperties.getListener().isObservationEnabled());
        // Retry three times at two-second intervals before the listener's recovery path runs.
        factory.setCommonErrorHandler(
                new DefaultErrorHandler(new FixedBackOff(2000L, 3)));
        return factory;
    }
}
