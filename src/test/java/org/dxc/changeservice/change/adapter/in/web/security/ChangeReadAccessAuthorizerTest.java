package org.dxc.changeservice.change.adapter.in.web.security;

import org.dxc.changeservice.change.features.queries.get_change_by_id.application.port.in.IGetChangeByIdHandler;
import org.dxc.changeservice.change.features.queries.shared.application.ports.out.IChangeTeamLeadAssignment;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@DisplayName("Change read access authorizer")
@ExtendWith(MockitoExtension.class)
class ChangeReadAccessAuthorizerTest {

    @Mock
    private IGetChangeByIdHandler getChangeByIdHandler;

    @Mock
    private IChangeTeamLeadAssignment teamLeadAssignment;

    @Test
    void given_outsourcing_manager_with_matching_client_campus_when_change_is_read_then_access_is_granted() {
        boolean allowed = authorizer().readScope(
                jwt("manager-1", "client-campus-1"), authentication("OUTSOURCING_MANAGER"))
                .allows("change-lead-1", "client-campus-1", "owner-campus-1");

        assertThat(allowed).isTrue();
    }

    @Test
    void given_change_manager_with_matching_owner_campus_when_change_is_read_then_access_is_granted() {
        boolean allowed = authorizer().readScope(
                jwt("change-manager-1", "owner-campus-1"), authentication("CHANGE_MANAGER"))
                .allows("change-lead-1", "client-campus-1", "owner-campus-1");

        assertThat(allowed).isTrue();
    }

    @Test
    void given_change_manager_with_different_owner_campus_when_change_is_read_then_access_is_denied() {
        boolean allowed = authorizer().readScope(
                jwt("change-manager-1", "other-campus"), authentication("CHANGE_MANAGER"))
                .allows("change-lead-1", "client-campus-1", "owner-campus-1");

        assertThat(allowed).isFalse();
    }

    @Test
    void given_incident_manager_with_matching_owner_campus_when_change_is_read_then_access_is_granted() {
        boolean allowed = authorizer().readScope(
                jwt("incident-manager-1", "owner-campus-1"), authentication("INCIDENT_MANAGER"))
                .allows("change-lead-1", "client-campus-1", "owner-campus-1");

        assertThat(allowed).isTrue();
    }

    @Test
    void given_incident_manager_with_different_owner_campus_when_change_is_read_then_access_is_denied() {
        boolean allowed = authorizer().readScope(
                jwt("incident-manager-1", "other-campus"), authentication("INCIDENT_MANAGER"))
                .allows("change-lead-1", "client-campus-1", "owner-campus-1");

        assertThat(allowed).isFalse();
    }

    @Test
    void given_incident_manager_with_blank_campus_id_when_read_scope_is_created_then_authorization_denied_is_thrown() {
        assertThatThrownBy(() -> authorizer().readScope(
                jwt("incident-manager-1", "   "), authentication("INCIDENT_MANAGER")))
                .isInstanceOf(AuthorizationDeniedException.class);
    }

    @Test
    void given_change_lead_reading_their_own_change_when_change_is_read_then_access_is_granted() {
        boolean allowed = authorizer().readScope(
                jwt("change-lead-1", "any-campus"), authentication("CHANGE_LEAD"))
                .allows("change-lead-1", "client-campus-1", "owner-campus-1");

        assertThat(allowed).isTrue();
    }

    @Test
    void given_internal_service_caller_when_change_is_read_then_access_is_unrestricted() {
        boolean allowed = authorizer().readScope(
                jwt("change-service", null), authentication("CHANGE_SERVICE_INTERNAL_CALLER"))
                .allows("another-lead", "client-campus-1", "owner-campus-1");

        assertThat(allowed).isTrue();
    }

    @Test
    void given_team_lead_when_read_scope_is_created_then_assigned_change_visibility_is_enabled() {
        assertThat(authorizer().readScope(
                jwt("team-lead-1", null), authentication("TEAM_LEAD"))
                .allowAssignedTeamLeadChanges()).isTrue();
    }

    @Test
    void given_team_lead_with_current_assignment_when_change_is_read_then_access_is_granted() {
        UUID changeId = UUID.randomUUID();
        when(teamLeadAssignment.hasCurrentAssignment(changeId, "team-lead-1")).thenReturn(true);

        assertThatCode(() -> authorizer().authorize(
                jwt("team-lead-1", null),
                authentication("TEAM_LEAD"),
                changeId,
                "another-change-lead",
                "client-campus-1",
                "owner-campus-1"
        )).doesNotThrowAnyException();
    }

    @Test
    void given_team_lead_without_current_assignment_when_change_is_read_then_access_is_denied() {
        UUID changeId = UUID.randomUUID();
        when(teamLeadAssignment.hasCurrentAssignment(changeId, "team-lead-1")).thenReturn(false);

        assertThatThrownBy(() -> authorizer().authorize(
                jwt("team-lead-1", null),
                authentication("TEAM_LEAD"),
                changeId,
                "another-change-lead",
                "client-campus-1",
                "owner-campus-1"
        )).isInstanceOf(AuthorizationDeniedException.class);
    }

    @Test
    void given_caller_without_any_matching_roles_when_read_scope_is_created_then_authorization_denied_is_thrown() {
        assertThatThrownBy(() -> authorizer().readScope(
                jwt("random-user", "campus-1"), authentication("UNKNOWN_ROLE")))
                .isInstanceOf(AuthorizationDeniedException.class)
                .hasMessageContaining("not allowed to read this change");
    }

    @Test
    void given_outsourcing_manager_with_blank_campus_id_when_read_scope_is_created_then_client_campus_read_is_disabled() {
        assertThatThrownBy(() -> authorizer().readScope(
                jwt("manager-1", "   "), authentication("OUTSOURCING_MANAGER")))
                .isInstanceOf(AuthorizationDeniedException.class);
    }

    @Test
    void given_change_manager_with_null_campus_id_when_read_scope_is_created_then_owner_campus_read_is_disabled() {
        assertThatThrownBy(() -> authorizer().readScope(
                jwt("manager-1", null), authentication("CHANGE_MANAGER")))
                .isInstanceOf(AuthorizationDeniedException.class);
    }

    @Test
    void given_change_id_when_authorize_change_id_invoked_then_change_is_fetched_and_authorized() {
        UUID changeId = UUID.randomUUID();
        org.dxc.changeservice.change.features.queries.shared.application.dtos.ChangeDetailResponse detail =
                new org.dxc.changeservice.change.features.queries.shared.application.dtos.ChangeDetailResponse(
                        changeId, "CHG-001", "Title", "Desc", "client-1", "owner-1",
                        "DRAFT", "POSSIBLE", "MINOR", 3, "LOW", "lead-1",
                        Instant.now(), 0, 0);

        when(getChangeByIdHandler.handle(org.mockito.ArgumentMatchers.any())).thenReturn(detail);

        assertThatCode(() -> authorizer().authorizeChangeId(
                jwt("lead-1", null),
                authentication("CHANGE_LEAD"),
                changeId
        )).doesNotThrowAnyException();
    }

    @Test
    void given_null_authentication_when_read_scope_is_created_then_authorization_denied_is_thrown() {
        assertThatThrownBy(() -> authorizer().readScope(
                jwt("user-1", "campus-1"), null))
                .isInstanceOf(AuthorizationDeniedException.class);
    }

    private ChangeReadAccessAuthorizer authorizer() {
        return new ChangeReadAccessAuthorizer(getChangeByIdHandler, teamLeadAssignment);
    }

    private Jwt jwt(String subject, String campusId) {
        Jwt.Builder builder = Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject(subject)
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(60));
        if (campusId != null) {
            builder.claim("campus_id", campusId);
        }
        return builder.build();
    }

    private Authentication authentication(String role) {
        return new TestingAuthenticationToken(
                "principal", null, List.of(new SimpleGrantedAuthority("ROLE_" + role)));
    }
}
