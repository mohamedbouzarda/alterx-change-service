package org.dxc.changeservice.platform.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Optional;

/**
 * Configures Spring Data auditing for entities created or modified by an authenticated user.
 */
@Configuration
public class AuditingConfig {

    /**
     * Extracts the authenticated user's subject from the JWT token and exposes it to Spring Data auditing.
     *
     * @return auditor provider backed by the current security context
     */
    @Bean
    public AuditorAware<String> auditorAware() {
        return () -> {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated()) return Optional.empty();
            if (auth.getPrincipal() instanceof Jwt jwt) {
                return Optional.ofNullable(jwt.getSubject());
            }
            return Optional.ofNullable(auth.getName());
        };
    }
}
