package org.dxc.changeservice.change.features.commands.assign_team_lead.application.exceptions;

import org.dxc.changeservice.seedwork.application.exceptions.AbstractApplicationException;

/**
 * Raised when User Service confirms that a user cannot be assigned as a Team Lead.
 */
public final class TeamLeadNotEligibleException extends AbstractApplicationException {

    public TeamLeadNotEligibleException(String userId) {
        super("User " + userId + " is not eligible to be assigned as a Team Lead.");
    }

    @Override
    public int getHttpStatus() {
        return 422;
    }

    @Override
    public String getErrorCode() {
        return "TEAM_LEAD_NOT_ELIGIBLE";
    }
}
