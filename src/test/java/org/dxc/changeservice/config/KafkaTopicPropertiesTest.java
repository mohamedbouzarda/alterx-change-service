package org.dxc.changeservice.config;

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
class KafkaTopicPropertiesTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ConfigurationPropertiesAutoConfiguration.class))
            .withUserConfiguration(TestConfig.class);

    @Test
    void given_topic_properties_when_context_starts_then_topics_are_bound_from_externalized_configuration() {
        contextRunner
                .withPropertyValues(
                        "app.kafka.topics.produced.change-created=change.created.v1",
                        "app.kafka.topics.produced.team-lead-assignment-auto-rejected=change.action.team-lead-assignment-auto-rejected.v1",
                        "app.kafka.topics.consumed.schedule-confirmed=scheduler.schedule-confirmed.v1",
                        "app.kafka.topics.outbox-event-types.CHANGE_CREATED=change.created.v1",
                        "app.kafka.topics.outbox-event-types.TEAM_LEAD_ASSIGNMENT_AUTO_REJECTED=change.action.team-lead-assignment-auto-rejected.v1"
                )
                .run(context -> {
                    KafkaTopicProperties properties = context.getBean(KafkaTopicProperties.class);

                    assertThat(properties.getProduced())
                            .containsEntry("change-created", "change.created.v1")
                            .containsEntry("team-lead-assignment-auto-rejected", "change.action.team-lead-assignment-auto-rejected.v1");
                    assertThat(properties.getConsumed())
                            .containsEntry("schedule-confirmed", "scheduler.schedule-confirmed.v1");
                    assertThat(properties.topicForOutboxEventType("CHANGE_CREATED"))
                            .isEqualTo("change.created.v1");
                    assertThat(properties.topicForOutboxEventType("TEAM_LEAD_ASSIGNMENT_AUTO_REJECTED"))
                            .isEqualTo("change.action.team-lead-assignment-auto-rejected.v1");
                });
    }

    @Test
    void given_missing_outbox_event_type_mapping_when_topic_is_resolved_then_clear_exception_is_thrown() {
        KafkaTopicProperties properties = new KafkaTopicProperties();

        assertThatThrownBy(() -> properties.topicForOutboxEventType("UNKNOWN_EVENT"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("No Kafka topic configured for outbox event type: UNKNOWN_EVENT");
    }

    @Configuration(proxyBeanMethods = false)
    @EnableConfigurationProperties(KafkaTopicProperties.class)
    static class TestConfig {
    }
}
