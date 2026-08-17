package org.dxc.changeservice.change.features.commands.assign_team_lead.application.port.out;

import java.util.Set;

/**
 * Minimal identity and authorization facts supplied by User Service.
 *
 * @param id user identifier
 * @param active whether the account is active
 * @param roles global roles assigned to the account
 */
public record UserAccessContext(String id, boolean active, Set<String> roles) {

    public UserAccessContext {
        roles = Set.copyOf(roles);
    }
}
