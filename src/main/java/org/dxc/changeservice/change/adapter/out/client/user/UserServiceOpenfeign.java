package org.dxc.changeservice.change.adapter.out.client.user;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import org.dxc.changeservice.change.features.queries.common.ports.out.IUserService;
import org.dxc.changeservice.change.features.queries.common.dtos.UserResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Optional;
/**
 * Contract for user service openfeign.
 */

@Component
public class UserServiceOpenfeign implements IUserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceOpenfeign.class);
    private final UserServiceOpenfeignClient userServiceOpenfeignClient;
    /**
     * Initializes UserServiceOpenfeign with its required collaborators.
     *
     * @param userServiceOpenfeignClient user service openfeign client
     */

    public UserServiceOpenfeign(UserServiceOpenfeignClient userServiceOpenfeignClient) {
        this.userServiceOpenfeignClient = userServiceOpenfeignClient;
    }
    /**
     * Finds a user summary by its identifier.
     *
     * @param userId user id
     * @return result
     */
    @CircuitBreaker(name = "user-service_findUserById", fallbackMethod = "fallbackFindUserById")
    @Retry(name = "user-service_findUserById", fallbackMethod = "fallbackFindUserById")
    @RateLimiter(name = "user-service_findUserById", fallbackMethod = "fallbackFindUserById")
    @Override
    public Optional<UserResponse> findUserById(String userId) {
        return userServiceOpenfeignClient.findUserById(userId);
    }
    /**
     * Fallback method. The signature must match the parent method + a Throwable parameter.
     */

    public Optional<UserResponse> fallbackFindUserById(String userId, Throwable t) {
        log.warn("User Service unavailable (Reason: {}) — returning empty for userId={}. " +
                "Names will be null in the response.", t.getMessage(), userId);
        return Optional.empty();
    }
}
