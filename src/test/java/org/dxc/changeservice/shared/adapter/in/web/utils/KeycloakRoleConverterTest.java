package org.dxc.changeservice.shared.adapter.in.web.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("KeycloakRoleConverter web utility")
class KeycloakRoleConverterTest {

    @Test
    void given_realm_and_change_service_roles_when_converted_then_role_authorities_are_extracted() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject("user-1")
                .issuedAt(Instant.parse("2026-05-25T08:00:00Z"))
                .expiresAt(Instant.parse("2026-05-25T09:00:00Z"))
                .claim("preferred_username", "saaden")
                .claim("realm_access", Map.of("roles", List.of("change-lead")))
                .claim("resource_access", Map.of(
                        "change-service", Map.of("roles", List.of("teamLead", "CHANGE_MANAGER")),
                        "other-service", Map.of("roles", List.of("IgnoredRole"))
                ))
                .build();

        Authentication authentication = new KeycloakRoleConverter().convert(jwt);

        assertThat(authentication.getName()).isEqualTo("saaden");
        assertThat(authentication.getAuthorities())
                .extracting(Object::toString)
                .containsExactlyInAnyOrder("ROLE_CHANGE_LEAD", "ROLE_TEAM_LEAD", "ROLE_CHANGE_MANAGER");
    }

    @Test
    void given_jwt_without_roles_when_converted_then_authentication_has_no_authorities() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject("user-1")
                .claim("preferred_username", "saaden")
                .build();

        Authentication authentication = new KeycloakRoleConverter().convert(jwt);

        assertThat(authentication.getAuthorities()).isEmpty();
    }

    @Test
    void given_claims_missing_roles_key_when_converted_then_authentication_has_no_authorities() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject("user-1")
                .claim("preferred_username", "saaden")
                .claim("realm_access", Map.of("other", "data"))
                .claim("resource_access", Map.of(
                        "change-service", Map.of("other", "data")
                ))
                .build();

        Authentication authentication = new KeycloakRoleConverter().convert(jwt);

        assertThat(authentication.getAuthorities()).isEmpty();
    }
}
