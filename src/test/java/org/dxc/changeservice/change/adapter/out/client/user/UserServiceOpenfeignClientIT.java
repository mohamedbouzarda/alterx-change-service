package org.dxc.changeservice.change.adapter.out.client.user;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.dxc.changeservice.change.features.queries.common.dtos.UserResponse;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        classes = UserServiceOpenfeignClientIT.FeignClientTestConfiguration.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
                "eureka.client.enabled=false",
                "spring.cloud.discovery.enabled=false",
                "springdoc.api-docs.enabled=false",
                "springdoc.swagger-ui.enabled=false",
                "management.endpoints.enabled-by-default=false",
                "management.health.circuitbreakers.enabled=false",
                "management.health.ratelimiters.enabled=false"
        }
)
@DisplayName("UserServiceOpenfeignClient HTTP integration")
class UserServiceOpenfeignClientIT {

    private static HttpServer server;

    @Autowired
    private UserServiceOpenfeignClient client;

    @Autowired
    private UserServiceOpenfeign adapter;

    @DynamicPropertySource
    static void registerFeignProperties(DynamicPropertyRegistry registry) {
        ensureServerStarted();
        registry.add("feign.clients.user-service.url", () -> "http://localhost:" + server.getAddress().getPort());
    }

    @AfterAll
    static void given_test_server_after_all_tests_then_server_is_stopped() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void given_existing_user_when_feign_client_calls_user_service_then_user_response_is_decoded() {
        Optional<UserResponse> response = client.findUserById("user-1");

        assertThat(response).isPresent();
        assertThat(response.get().id()).isEqualTo("user-1");
        assertThat(response.get().firstName()).isEqualTo("Saaden");
        assertThat(response.get().lastName()).isEqualTo("Yassin");
        assertThat(response.get().email()).isEqualTo("saaden@example.com");
    }

    @Test
    void given_missing_user_when_adapter_calls_user_service_then_empty_optional_is_returned() {
        Optional<UserResponse> response = adapter.findUserById("missing");

        assertThat(response).isEmpty();
    }

    private static void ensureServerStarted() {
        if (server != null) {
            return;
        }
        try {
            server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            server.createContext("/users/user-1", UserServiceOpenfeignClientIT::writeUserResponse);
            server.createContext("/users/missing", UserServiceOpenfeignClientIT::writeNotFoundResponse);
            server.start();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to start user-service test server", e);
        }
    }

    private static void writeUserResponse(HttpExchange exchange) throws IOException {
        byte[] response = """
                {
                  "id": "user-1",
                  "firstName": "Saaden",
                  "lastName": "Yassin",
                  "email": "saaden@example.com"
                }
                """.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, response.length);
        exchange.getResponseBody().write(response);
        exchange.close();
    }

    private static void writeNotFoundResponse(HttpExchange exchange) throws IOException {
        byte[] response = """
                {
                  "code": "RESOURCE_NOT_FOUND",
                  "detail": "User was not found."
                }
                """.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(404, response.length);
        exchange.getResponseBody().write(response);
        exchange.close();
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration(exclude = {
            DataSourceAutoConfiguration.class,
            DataSourceTransactionManagerAutoConfiguration.class,
            HibernateJpaAutoConfiguration.class,
            FlywayAutoConfiguration.class
    })
    @EnableFeignClients(clients = UserServiceOpenfeignClient.class)
    @Import(UserServiceOpenfeign.class)
    static class FeignClientTestConfiguration {
    }
}
