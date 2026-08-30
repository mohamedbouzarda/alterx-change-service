package org.dxc.changeservice.platform.config;

import org.dxc.changeservice.shared.adapter.in.web.utils.KeycloakRoleConverter;
import org.dxc.changeservice.shared.adapter.in.web.exceptions.SecurityAccessDeniedHandler;
import org.dxc.changeservice.shared.adapter.in.web.exceptions.SecurityAuthenticationEntryPoint;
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
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Configures stateless JWT resource-server authentication, endpoint authorization,
 * security headers, and Keycloak role mapping.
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
    @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}")
    private String issuerUri;
    @Value("${app.security.expected-audience}")
    private String expectedAudience;

    public SecurityConfig(KeycloakRoleConverter keycloakRoleConverter,
                          SecurityAuthenticationEntryPoint authenticationEntryPoint,
                          SecurityAccessDeniedHandler accessDeniedHandler,
                          @Value("${app.security.public-api-docs:false}") boolean publicApiDocs,
                          @Value("${app.security.public-metrics:false}") boolean publicMetrics) {
        this.keycloakRoleConverter = keycloakRoleConverter;
        this.authenticationEntryPoint = authenticationEntryPoint;
        this.accessDeniedHandler = accessDeniedHandler;
        this.publicApiDocs = publicApiDocs;
        this.publicMetrics = publicMetrics;
    }

    /**
     * Builds the stateless filter chain for this resource server.
     *
     * <p>Health and error endpoints are public. Metrics and OpenAPI endpoints are public only
     * when their explicit configuration flags are enabled.</p>
     *
     * @param http Spring Security's HTTP configuration builder
     * @return configured security filter chain
     * @throws Exception if Spring Security cannot build the filter chain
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
                            "/actuator/health/**",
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
     * Creates a decoder that validates the Keycloak issuer and requires this service's audience.
     *
     * @return configured JWT decoder
     */
    @Bean
    public JwtDecoder jwtDecoder() {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withIssuerLocation(issuerUri).build();

        OAuth2TokenValidator<Jwt> withAudience =
                new DelegatingOAuth2TokenValidator<>(
                        JwtValidators.createDefaultWithIssuer(issuerUri),
                        new JwtClaimValidator<List<String>>("aud",
                                aud -> aud != null && aud.contains(expectedAudience)));

        decoder.setJwtValidator(withAudience);
        return decoder;
    }

    /**
     * Maps Keycloak {@code realm_access.roles} values to Spring Security {@code ROLE_*} authorities.
     *
     * @return configured JWT authentication converter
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
