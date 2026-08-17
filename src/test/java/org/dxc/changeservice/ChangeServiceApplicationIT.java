package org.dxc.changeservice;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.dxc.changeservice.seedwork.application.ports.out.IFileStorage;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(properties = "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}")
@ActiveProfiles("test")
@Testcontainers
@EmbeddedKafka(partitions = 1)
@DisplayName("Change service application context")
class ChangeServiceApplicationIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @MockitoBean
    IFileStorage fileStorage;

    @MockitoBean
    JwtDecoder jwtDecoder;

    @Test
    void given_application_context_when_started_then_all_required_beans_are_loaded() {
    }

}
