package org.dxc.changeservice.change.adapter.out.client.user;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.port.out.IUserAccessContextQuery;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.port.out.UserAccessContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class UserServiceOpenfeign implements IUserAccessContextQuery {

    private static final Logger log = LoggerFactory.getLogger(UserServiceOpenfeign.class);
    private final UserServiceOpenfeignClient userServiceOpenfeignClient;

    public UserServiceOpenfeign(UserServiceOpenfeignClient userServiceOpenfeignClient) {
        this.userServiceOpenfeignClient = userServiceOpenfeignClient;
    }

    @Override
    @CircuitBreaker(name = "user-service_findAccessContext", fallbackMethod = "fallbackFindAccessContext")
    @Retry(name = "user-service_findAccessContext")
    @RateLimiter(name = "user-service_findAccessContext")
    public Optional<UserAccessContext> findAccessContextByUserId(String userId) {
        return userServiceOpenfeignClient.findAccessContextByUserId(userId);
    }

    public Optional<UserAccessContext> fallbackFindAccessContext(String userId, Throwable t) {
        log.warn("User Service access-context lookup failed for userId={}: {}", userId, t.getClass().getSimpleName());
        return Optional.empty();
    }

}
