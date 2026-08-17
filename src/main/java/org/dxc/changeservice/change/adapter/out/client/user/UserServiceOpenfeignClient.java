package org.dxc.changeservice.change.adapter.out.client.user;

import org.dxc.changeservice.change.features.commands.assign_team_lead.application.port.out.UserAccessContext;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Optional;

@FeignClient(
        name = "user-service",
        url = "${feign.clients.user-service.url}",
        configuration = UserServiceFeignOAuth2Config.class
)
public interface UserServiceOpenfeignClient {
    @GetMapping("/users/{userId}/access-context")
    Optional<UserAccessContext> findAccessContextByUserId(@PathVariable String userId);
}
