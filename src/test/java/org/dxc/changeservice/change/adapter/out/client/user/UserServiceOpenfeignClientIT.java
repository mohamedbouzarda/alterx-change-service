package org.dxc.changeservice.change.adapter.out.client.user;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.port.out.UserAccessContext;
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
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        classes = UserServiceOpenfeignClientIT.FeignClientTestConfiguration.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
                "eureka.client.enabled=false",
                "spring.cloud.discovery.enabled=false",
                "spring.cloud.openfeign.oauth2.enabled=false",
                "springdoc.api-docs.enabled=false",
                "springdoc.swagger-ui.enabled=false",
                "management.endpoints.access.default=none",
                "management.health.circuitbreakers.enabled=false",
                "management.health.ratelimiters.enabled=false"
        }
)
@DisplayName("UserServiceOpenfeignClient HTTP integration")
class UserServiceOpenfeignClientIT {

    private static HttpServer server;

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
    void given_existing_user_when_access_context_is_requested_then_generic_access_facts_are_decoded() {
        Optional<UserAccessContext> response = adapter.findAccessContextByUserId("user-1");

        assertThat(response).contains(new UserAccessContext("user-1", true, Set.of("TEAM_LEAD", "CHANGE_LEAD"), "campus-1", "user-1"));
    }

    @Test
    void given_missing_user_when_access_context_is_requested_then_empty_optional_is_returned() {
        Optional<UserAccessContext> response = adapter.findAccessContextByUserId("missing");

        assertThat(response).isEmpty();
    }

    private static void ensureServerStarted() {
        if (server != null) {
            return;
        }
        try {
            server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            server.createContext("/users/user-1/access-context", UserServiceOpenfeignClientIT::writeUserAccessContext);
            server.createContext("/users/missing/access-context", UserServiceOpenfeignClientIT::writeNotFoundResponse);
            server.start();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to start user-service test server", e);
        }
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

    private static void writeUserAccessContext(HttpExchange exchange) throws IOException {
        byte[] response = """
                {
                  "id": "user-1",
                  "active": true,
                  "roles": ["TEAM_LEAD", "CHANGE_LEAD"],
                  "campusId": "campus-1",
                  "authId": "user-1"
                }
                """.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, response.length);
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
