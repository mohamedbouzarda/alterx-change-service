package org.dxc.changeservice.change.features.commands.assign_team_lead.application.port.out;

import java.util.Set;

/**
 * Minimal identity and authorization facts supplied by User Service.
 *
 * @param id user identifier
 * @param active whether the account is active
 * @param roles global roles assigned to the account
 * @param campusId campus of the user's team, or {@code null} when it is unknown; never assumed to match
 * @param authId identity-provider subject of the user (the token {@code sub}), or {@code null} when unknown;
 *               the identifier under which a Team Lead is recorded, so that their own token matches it
 */
public record UserAccessContext(String id, boolean active, Set<String> roles, String campusId, String authId) {

    public UserAccessContext {
        roles = Set.copyOf(roles);
    }
}
