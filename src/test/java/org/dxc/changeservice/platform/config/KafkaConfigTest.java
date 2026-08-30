package org.dxc.changeservice.platform.config;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.dxc.changeservice.platform.config.KafkaConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.support.serializer.JsonDeserializer;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("KafkaConfig")
class KafkaConfigTest {

    @Test
    void given_kafka_properties_when_producer_factory_is_created_then_externalized_delivery_settings_are_applied() {
        KafkaConfig config = config();

        ProducerFactory<String, String> producerFactory = config.producerFactory();

        assertThat(producerFactory.getConfigurationProperties())
                .containsEntry(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, List.of("localhost:29092"))
                .containsEntry(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class)
                .containsEntry(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class)
                .containsEntry(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, "true")
                .containsEntry(ProducerConfig.ACKS_CONFIG, "all")
                .containsEntry(ProducerConfig.RETRIES_CONFIG, 3)
                .containsEntry(ProducerConfig.MAX_IN_FLIGHT_REQUESTS_PER_CONNECTION, "1")
                .containsEntry(ProducerConfig.MAX_BLOCK_MS_CONFIG, "5000");
    }

    @Test
    void given_kafka_properties_when_consumer_factory_is_created_then_externalized_consumer_settings_are_applied() {
        KafkaConfig config = config();

        ConsumerFactory<String, Object> consumerFactory = config.consumerFactory();

        assertThat(consumerFactory.getConfigurationProperties())
                .containsEntry(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, List.of("localhost:29092"))
                .containsEntry(ConsumerConfig.GROUP_ID_CONFIG, "change-service")
                .containsEntry(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class)
                .containsEntry(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class)
                .containsEntry(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false)
                .containsEntry(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest")
                .containsEntry(JsonDeserializer.TRUSTED_PACKAGES, "org.dxc.changeservice.*")
                .containsEntry(JsonDeserializer.USE_TYPE_INFO_HEADERS, "false")
                .containsEntry(ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG, "10000")
                .containsEntry(ConsumerConfig.HEARTBEAT_INTERVAL_MS_CONFIG, "3000");
    }

    @Test
    void given_kafka_properties_when_listener_factory_is_created_then_externalized_listener_settings_are_applied() {
        KafkaConfig config = config();

        assertThat(config.kafkaListenerContainerFactory().getContainerProperties())
                .extracting(ContainerProperties::getAckMode,
                        ContainerProperties::isMissingTopicsFatal,
                        ContainerProperties::isObservationEnabled)
                .containsExactly(ContainerProperties.AckMode.RECORD, false, true);
    }

    private static KafkaConfig config() {
        KafkaProperties properties = new KafkaProperties();
        properties.setBootstrapServers(List.of("localhost:29092"));

        properties.getProducer().setAcks("all");
        properties.getProducer().setRetries(3);
        properties.getProducer().setKeySerializer(StringSerializer.class);
        properties.getProducer().setValueSerializer(StringSerializer.class);
        properties.getProducer().getProperties().put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, "true");
        properties.getProducer().getProperties().put(ProducerConfig.MAX_IN_FLIGHT_REQUESTS_PER_CONNECTION, "1");
        properties.getProducer().getProperties().put(ProducerConfig.MAX_BLOCK_MS_CONFIG, "5000");

        properties.getConsumer().setGroupId("change-service");
        properties.getConsumer().setAutoOffsetReset("earliest");
        properties.getConsumer().setEnableAutoCommit(false);
        properties.getConsumer().setKeyDeserializer(StringDeserializer.class);
        properties.getConsumer().setValueDeserializer(JsonDeserializer.class);
        properties.getConsumer().getProperties().put(JsonDeserializer.TRUSTED_PACKAGES, "org.dxc.changeservice.*");
        properties.getConsumer().getProperties().put(JsonDeserializer.USE_TYPE_INFO_HEADERS, "false");
        properties.getConsumer().getProperties().put(ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG, "10000");
        properties.getConsumer().getProperties().put(ConsumerConfig.HEARTBEAT_INTERVAL_MS_CONFIG, "3000");

        properties.getListener().setAckMode(ContainerProperties.AckMode.RECORD);
        properties.getListener().setMissingTopicsFatal(false);
        properties.getListener().setObservationEnabled(true);
        properties.getTemplate().setObservationEnabled(true);

        return new KafkaConfig(properties);
    }
}
