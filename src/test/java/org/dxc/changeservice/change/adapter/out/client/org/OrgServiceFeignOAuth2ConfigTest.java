package org.dxc.changeservice.change.adapter.out.client.org;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.dxc.changeservice.change.adapter.out.client.user.UserServiceFeignOAuth2Config;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.cloud.openfeign.FeignAutoConfiguration;
import org.springframework.cloud.openfeign.FeignClientFactory;
import org.springframework.cloud.openfeign.FeignClientSpecification;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.core.OAuth2AccessToken;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@DisplayName("Per-client Feign OAuth2 interceptor isolation")
class OrgServiceFeignOAuth2ConfigTest {

    @ParameterizedTest
    @ValueSource(strings = {"org-service", "user-service"})
    void given_parent_oauth_interceptor_when_client_calls_then_only_its_registration_is_used(String registration) {
        OAuth2AuthorizedClientManager manager = mock(OAuth2AuthorizedClientManager.class);
        OAuth2AuthorizedClient client = mock(OAuth2AuthorizedClient.class);
        when(client.getAccessToken()).thenReturn(new OAuth2AccessToken(
                OAuth2AccessToken.TokenType.BEARER, "test-token", Instant.now(), Instant.now().plusSeconds(60)));
        when(manager.authorize(any())).thenReturn(client);

        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(FeignAutoConfiguration.class))
                .withPropertyValues("spring.cloud.openfeign.oauth2.enabled=true")
                .withBean(OAuth2AuthorizedClientManager.class, () -> manager)
                .run(parent -> {
                    assertThat(parent).hasNotFailed();
                    assertThat(parent).hasBean("defaultOAuth2AccessTokenInterceptor");
                    FeignClientFactory factory = new FeignClientFactory();
                    try {
                        factory.setApplicationContext(parent.getSourceApplicationContext());
                        factory.setConfigurations(List.of(
                                new FeignClientSpecification("org-service", "org", new Class<?>[]{OrgServiceFeignOAuth2Config.class}),
                                new FeignClientSpecification("user-service", "user", new Class<?>[]{UserServiceFeignOAuth2Config.class})));
                        var interceptors = factory.getInstances(registration, RequestInterceptor.class);
                        assertThat(interceptors).hasSize(1);
                        RequestTemplate request = new RequestTemplate();
                        request.target("http://localhost:8083");
                        interceptors.values().forEach(interceptor -> interceptor.apply(request));
                        assertThat(request.headers().get("Authorization")).containsExactly("Bearer test-token");
                        verify(manager).authorize(argThat(argument -> registration.equals(argument.getClientRegistrationId())));
                        verifyNoMoreInteractions(manager);
                    } finally {
                        factory.destroy();
                    }
                });
    }
}
