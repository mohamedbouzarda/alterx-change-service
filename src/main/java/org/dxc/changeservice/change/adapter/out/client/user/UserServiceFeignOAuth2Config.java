package org.dxc.changeservice.change.adapter.out.client.user;

import org.springframework.cloud.openfeign.security.OAuth2AccessTokenInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;

/** Per-client OAuth configuration kept out of component scanning. */
public class UserServiceFeignOAuth2Config {

    // Shadow the parent interceptor so hostname-based registration lookup never runs.
    @Bean("defaultOAuth2AccessTokenInterceptor")
    @ConditionalOnBean(OAuth2AuthorizedClientManager.class)
    OAuth2AccessTokenInterceptor userServiceAccessTokenInterceptor(
            OAuth2AuthorizedClientManager authorizedClientManager) {
        return new OAuth2AccessTokenInterceptor("user-service", authorizedClientManager);
    }
}
