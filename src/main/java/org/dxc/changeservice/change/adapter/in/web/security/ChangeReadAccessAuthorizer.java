package org.dxc.changeservice.change.adapter.in.web.security;

import org.dxc.changeservice.change.features.queries.shared.application.dtos.ChangeDetailResponse;
import org.dxc.changeservice.change.features.queries.shared.application.ports.out.IChangeTeamLeadAssignment;
import org.dxc.changeservice.change.features.queries.filter_changes.application.ChangeReadScope;
import org.dxc.changeservice.change.features.queries.get_change_by_id.application.GetChangeByIdQuery;
import org.dxc.changeservice.change.features.queries.get_change_by_id.application.port.in.IGetChangeByIdHandler;
import org.springframework.security.core.Authentication;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Applies server-side, role-aware read access rules for Change resources.
 */
@Component
public class ChangeReadAccessAuthorizer {

    private static final String INTERNAL_CALLER = "ROLE_CHANGE_SERVICE_INTERNAL_CALLER";
    private static final String CHANGE_LEAD = "ROLE_CHANGE_LEAD";
    private static final String TEAM_LEAD = "ROLE_TEAM_LEAD";
    private static final String OUTSOURCING_MANAGER = "ROLE_OUTSOURCING_MANAGER";
    private static final String CHANGE_MANAGER = "ROLE_CHANGE_MANAGER";
    private static final String INCIDENT_MANAGER = "ROLE_INCIDENT_MANAGER";

    private final IGetChangeByIdHandler getChangeByIdHandler;
    private final IChangeTeamLeadAssignment teamLeadAssignment;

    public ChangeReadAccessAuthorizer(
            IGetChangeByIdHandler getChangeByIdHandler,
            IChangeTeamLeadAssignment teamLeadAssignment
    ) {
        this.getChangeByIdHandler = getChangeByIdHandler;
        this.teamLeadAssignment = teamLeadAssignment;
    }

    /**
     * Fails closed when none of the caller's roles grant read access to a Change.
     */
    public void authorize(
            Jwt jwt,
            Authentication authentication,
            UUID changeId,
            String changeLeadId,
            String clientCampusId,
            String ownerCampusId
    ) {
        ChangeReadScope scope = readScope(jwt, authentication);
        if (scope.allows(changeLeadId, clientCampusId, ownerCampusId)) {
            return;
        }
        if (scope.allowAssignedTeamLeadChanges()
                && teamLeadAssignment.hasCurrentAssignment(changeId, scope.callerId())) {
            return;
        }
        throw new AuthorizationDeniedException("The caller is not allowed to read this change");
    }

    /**
     * Authorizes a nested resource by loading and checking its parent Change.
     */
    public void authorizeChangeId(Jwt jwt, Authentication authentication, UUID changeId) {
        ChangeDetailResponse change = getChangeByIdHandler.handle(new GetChangeByIdQuery(changeId));
        authorize(
                jwt,
                authentication,
                changeId,
                change.changeLeadId(),
                change.clientCampusId(),
                change.ownerCampusId()
        );
    }

    /**
     * Creates database-applicable visibility constraints from trusted JWT claims
     * and authorities. The browser never supplies these values.
     */
    public ChangeReadScope readScope(Jwt jwt, Authentication authentication) {
        if (hasRole(authentication, INTERNAL_CALLER)) {
            return ChangeReadScope.fullAccess();
        }

        String callerCampusId = jwt.getClaimAsString("campus_id");
        boolean canReadOwnChanges = hasRole(authentication, CHANGE_LEAD);
        boolean canReadClientCampusChanges = hasRole(authentication, OUTSOURCING_MANAGER)
                && hasCampus(callerCampusId);
        boolean canReadOwnerCampusChanges = (hasRole(authentication, CHANGE_MANAGER)
                || hasRole(authentication, INCIDENT_MANAGER))
                && hasCampus(callerCampusId);
        boolean canReadAssignedTeamLeadChanges = hasRole(authentication, TEAM_LEAD);

        if (!canReadOwnChanges
                && !canReadClientCampusChanges
                && !canReadOwnerCampusChanges
                && !canReadAssignedTeamLeadChanges) {
            throw new AuthorizationDeniedException("The caller is not allowed to read this change");
        }

        return new ChangeReadScope(
                jwt.getSubject(),
                callerCampusId,
                canReadOwnChanges,
                canReadClientCampusChanges,
                canReadOwnerCampusChanges,
                canReadAssignedTeamLeadChanges,
                false
        );
    }

    private boolean hasCampus(String campusId) {
        return campusId != null && !campusId.isBlank();
    }

    private boolean hasRole(Authentication authentication, String authority) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(grantedAuthority -> authority.equals(grantedAuthority.getAuthority()));
    }
}
