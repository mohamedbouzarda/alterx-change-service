package org.dxc.changeservice.config;

import org.dxc.changeservice.seedwork.adapter.in.web.utils.KeycloakRoleConverter;
import org.dxc.changeservice.seedwork.adapter.in.web.exceptions.SecurityAccessDeniedHandler;
import org.dxc.changeservice.seedwork.adapter.in.web.exceptions.SecurityAuthenticationEntryPoint;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
/**
 * Configuration for security.
 */

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(jsr250Enabled = true)
public class SecurityConfig {

    private final KeycloakRoleConverter keycloakRoleConverter;
    private final SecurityAuthenticationEntryPoint authenticationEntryPoint;
    private final SecurityAccessDeniedHandler accessDeniedHandler;
    private final boolean publicApiDocs;
    private final boolean publicMetrics;
    /**
     * Creates a SecurityConfig instance.
     *
     * @param keycloakRoleConverter keycloak role converter value
     * @param authenticationEntryPoint authentication entry point value
     * @param accessDeniedHandler access denied handler value
     */

    public SecurityConfig(KeycloakRoleConverter keycloakRoleConverter,
                          SecurityAuthenticationEntryPoint authenticationEntryPoint,
                          SecurityAccessDeniedHandler accessDeniedHandler,
    /**
     * Configures the Spring Security filter chain.
     *
     * @param http http value
     * @return result
     */
                          @Value("${app.security.public-api-docs:false}") boolean publicApiDocs,
                          @Value("${app.security.public-metrics:false}") boolean publicMetrics) {
        this.keycloakRoleConverter = keycloakRoleConverter;
        this.authenticationEntryPoint = authenticationEntryPoint;
        this.accessDeniedHandler = accessDeniedHandler;
        this.publicApiDocs = publicApiDocs;
        this.publicMetrics = publicMetrics;
    }
    /**
     * Returns the security filter chain operation.
     *
     * @param http http value
     *
     * @return result of the operation
     */

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // ── Disable CSRF — stateless JWT service, no session cookies ────────
                .csrf(AbstractHttpConfigurer::disable)

                // ── Stateless — no server-side session state ─────────────────────────
                .sessionManagement(s -> s
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // ── Authorization rules ──────────────────────────────────────────────
                .authorizeHttpRequests(auth -> {
                    auth.requestMatchers(
                            "/actuator/health",
                            "/error"
                    ).permitAll();

                    if (publicMetrics) {
                        auth.requestMatchers(
                                "/actuator/prometheus",
                                "/actuator/info"
                        ).permitAll();
                    }

                    if (publicApiDocs) {
                        auth.requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**"
                        ).permitAll();
                    }

                    auth.anyRequest().authenticated();
                })

                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))

                // ── JWT resource server ──────────────────────────────────────────────
                .oauth2ResourceServer(oauth2 -> oauth2
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(keycloakRoleConverter)))

                // ── Security headers ─────────────────────────────────────────────────
                .headers(headers -> headers
                                // Prevents MIME-type sniffing attacks
                                .contentTypeOptions(ct -> {
                                })
                                // Prevents clickjacking — this is a REST API, never framed
                                .frameOptions(HeadersConfigurer.FrameOptionsConfig::deny)
                                // Enables browser XSS filtering (legacy browsers)
                                .xssProtection(xss -> {
                                })
                                // HSTS — forces HTTPS for 1 year, including subdomains
                                .httpStrictTransportSecurity(hsts -> hsts
                                        .includeSubDomains(true)
                                        .maxAgeInSeconds(31_536_000))
                                // CSP — this is a REST API: no scripts, no frames, no plugins
//                        .contentSecurityPolicy(csp -> csp
//                                .policyDirectives("default-src 'none'; frame-ancestors 'none'"))
                                .contentSecurityPolicy(csp -> csp
                                        .policyDirectives("default-src 'self'; script-src 'self' 'unsafe-inline'; style-src 'self' 'unsafe-inline'; img-src 'self' data:; connect-src 'self'; frame-ancestors 'none'"))
                                // Do not send Referer header to external sites
                                .referrerPolicy(referrer -> referrer
                                        .policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.NO_REFERRER))
                                // Prevent browsers from using cached pages after logout
                                .cacheControl(cache -> {
                                })
                );

        return http.build();
    }
    /**
     * Creates the converter that maps Keycloak JWT roles to Spring Security authorities.
     *
     * @return result
     */

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
            if (realmAccess == null) return List.of();

            @SuppressWarnings("unchecked")
            Collection<String> roles = (Collection<String>) realmAccess.get("roles");
            if (roles == null) return List.of();

            return roles.stream()
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + normalizeRole(role)))
                    .collect(Collectors.toList());
        });
        return converter;
    }

    private static String normalizeRole(String role) {
        return role
                .replaceAll("([a-z])([A-Z])", "$1_$2")
                .replace('-', '_')
                .toUpperCase(Locale.ROOT);
    }
}
