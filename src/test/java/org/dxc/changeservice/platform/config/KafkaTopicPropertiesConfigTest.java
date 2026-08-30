package org.dxc.changeservice.platform.config;

import org.dxc.changeservice.platform.config.KafkaTopicPropertiesConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.context.ConfigurationPropertiesAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("KafkaTopicProperties")
class KafkaTopicPropertiesConfigTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ConfigurationPropertiesAutoConfiguration.class))
            .withUserConfiguration(TestConfig.class);

    @Test
    void given_topic_properties_when_context_starts_then_topics_are_bound_from_externalized_configuration() {
        contextRunner
                .withPropertyValues(
                        "app.kafka.topics.produced.review-requests=change.review-requests.v1",
                        "app.kafka.topics.produced.notification-events=change.notification-events.v1",
                        "app.kafka.topics.consumed.schedule-confirmed=scheduler.schedule-confirmed.v1",
                        "app.kafka.topics.outbox-event-types.CHANGE_SUBMITTED_FOR_OUTSOURCING_REVIEW=change.review-requests.v1",
                        "app.kafka.topics.outbox-event-types.TEAM_LEAD_ASSIGNMENT_AUTO_REJECTED=change.notification-events.v1"
                )
                .run(context -> {
                    KafkaTopicPropertiesConfig properties = context.getBean(KafkaTopicPropertiesConfig.class);

                    assertThat(properties.getProduced())
                            .containsEntry("review-requests", "change.review-requests.v1")
                            .containsEntry("notification-events", "change.notification-events.v1");
                    assertThat(properties.getConsumed())
                            .containsEntry("schedule-confirmed", "scheduler.schedule-confirmed.v1");
                    assertThat(properties.topicForOutboxEventType("CHANGE_SUBMITTED_FOR_OUTSOURCING_REVIEW"))
                            .isEqualTo("change.review-requests.v1");
                    assertThat(properties.topicForOutboxEventType("TEAM_LEAD_ASSIGNMENT_AUTO_REJECTED"))
                            .isEqualTo("change.notification-events.v1");
                });
    }

    @Test
    void given_missing_outbox_event_type_mapping_when_topic_is_resolved_then_clear_exception_is_thrown() {
        KafkaTopicPropertiesConfig properties = new KafkaTopicPropertiesConfig();

        assertThatThrownBy(() -> properties.topicForOutboxEventType("UNKNOWN_EVENT"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("No Kafka topic configured for outbox event type: UNKNOWN_EVENT");
    }

    @Configuration(proxyBeanMethods = false)
    @EnableConfigurationProperties(KafkaTopicPropertiesConfig.class)
    static class TestConfig {
    }
}
