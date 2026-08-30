package org.dxc.changeservice.testsupport;

import org.dxc.changeservice.platform.config.KafkaConfig;
import org.junit.jupiter.api.DisplayName;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.test.context.ActiveProfiles;

@EnableKafka
@ActiveProfiles("test")
@SpringBootTest(classes = KafkaConfig.class, properties = {
        "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
        "spring.kafka.listener.auto-startup=true"
})
@DisplayName("Kafka adapter integration support")
public abstract class KafkaAdapterTestSupport {
}
