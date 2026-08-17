package org.dxc.changeservice.change.features.commands.assign_team_lead.application.port.out;

import java.util.Optional;

/**
 * Reads generic user identity and authorization facts from User Service.
 */
public interface IUserAccessContextQuery {

    /**
     * Returns the access context for a user.
     *
     * @param userId user identifier
     * @return the access context, or empty when the user does not exist
     */
    Optional<UserAccessContext> findAccessContextByUserId(String userId);
}
