package org.dxc.changeservice.change.features.queries.filter_changes.application;

/**
 * Server-derived read visibility constraints. These values never come from a
 * request parameter and are applied together with a caller's requested filter.
 */
public record ChangeReadScope(
        String callerId,
        String callerCampusId,
        boolean allowOwnChanges,
        boolean allowClientCampusChanges,
        boolean allowOwnerCampusChanges,
        boolean allowAssignedTeamLeadChanges,
        boolean unrestricted
) {
    public static ChangeReadScope fullAccess() {
        return new ChangeReadScope(null, null, false, false, false, false, true);
    }

    public boolean allows(String changeLeadId, String clientCampusId, String ownerCampusId) {
        if (unrestricted) {
            return true;
        }
        return (allowOwnChanges && callerId.equals(changeLeadId))
                || (allowClientCampusChanges && callerCampusId.equals(clientCampusId))
                || (allowOwnerCampusChanges && callerCampusId.equals(ownerCampusId));
    }
}
