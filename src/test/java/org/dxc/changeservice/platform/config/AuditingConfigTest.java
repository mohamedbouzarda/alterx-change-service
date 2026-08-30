package org.dxc.changeservice.platform.config;

import org.dxc.changeservice.platform.config.AuditingConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("AuditingConfig")
class AuditingConfigTest {

    @AfterEach
    void given_security_context_after_each_test_then_context_is_cleared() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void given_jwt_authentication_when_auditor_is_requested_then_subject_is_returned() {
        Jwt jwt = Jwt.withTokenValue("token").header("alg", "none").subject("user-1").build();
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(jwt, null, List.of()));
        AuditorAware<String> auditorAware = new AuditingConfig().auditorAware();

        assertThat(auditorAware.getCurrentAuditor()).contains("user-1");
    }

    @Test
    void given_non_jwt_authentication_when_auditor_is_requested_then_authentication_name_is_returned() {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("saaden", null, List.of()));
        AuditorAware<String> auditorAware = new AuditingConfig().auditorAware();

        assertThat(auditorAware.getCurrentAuditor()).contains("saaden");
    }
}
