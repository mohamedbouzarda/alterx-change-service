package org.dxc.changeservice.change.adapter.out.client.user;

import org.dxc.changeservice.change.features.queries.common.dtos.UserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Optional;

/**
 * Feign client for the User/Identity Service.
 * Fallback activates when:
 *   - The circuit is open (too many recent failures)
 *   - The call times out
 *   - The remote service returns 5xx
 *
 * Since discovery is disabled, url comes from configuration.
 * Add USER_SERVICE_URL to your .env for Docker and application-local.yml for local dev.
 */
/**
 * Contract for user service openfeign client.
 */
@FeignClient(
        name = "user-service",
        url = "${feign.clients.user-service.url}"
)
public interface UserServiceOpenfeignClient {
    @GetMapping("/users/{userId}")
    Optional<UserResponse> findUserById(@PathVariable String userId);
}