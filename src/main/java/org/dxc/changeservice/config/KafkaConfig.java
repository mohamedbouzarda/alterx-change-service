package org.dxc.changeservice.config;


import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.*;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;
/**
 * Configuration for kafka.
 */

@Configuration
@EnableConfigurationProperties({KafkaProperties.class, KafkaTopicProperties.class})
public class KafkaConfig {

    private final KafkaProperties kafkaProperties;
    /**
     * Initializes KafkaConfig with its required collaborators.
     *
     * @param kafkaProperties kafka properties
     */

    public KafkaConfig(KafkaProperties kafkaProperties) {
        this.kafkaProperties = kafkaProperties;
    }

    // =========================================================================
    // Producer
    // =========================================================================
    /**
     * Creates the Kafka producer factory used by the outbox relay.
     *
     * @return result
     */
    @Bean
    public ProducerFactory<String, String> producerFactory() {
        return new DefaultKafkaProducerFactory<>(kafkaProperties.buildProducerProperties());
    }
    /**
     * Creates the Kafka template used to publish integration events.
     *
     * @return result
     */

    @Bean
    public KafkaTemplate<String, String> kafkaTemplate() {
        KafkaTemplate<String, String> kafkaTemplate = new KafkaTemplate<>(producerFactory());
        kafkaTemplate.setObservationEnabled(kafkaProperties.getTemplate().isObservationEnabled());
        return kafkaTemplate;
    }

    // =========================================================================
    // Consumer
    // =========================================================================
    /**
     * Creates the Kafka consumer factory used by inbound adapters.
     *
     * @return result
     */
    @Bean
    public ConsumerFactory<String, Object> consumerFactory() {
        return new DefaultKafkaConsumerFactory<>(kafkaProperties.buildConsumerProperties());
    }
    /**
     * Creates the Kafka listener container factory for validated consumers.
     *
     * @return result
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
        // Retry 3 times with 2-second backoff before sending to DLT
        factory.setCommonErrorHandler(
                new DefaultErrorHandler(new FixedBackOff(2000L, 3)));
        return factory;
    }
}
