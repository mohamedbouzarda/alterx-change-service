package org.dxc.changeservice.change.features.queries.filter_pending_team_lead_decisions.application.projections;

import java.time.Instant;
import java.util.UUID;

/**
 * Flat projection of a pending review assignment with its Action and Change identity.
 */
public interface PendingTeamLeadDecisionProjection {
    UUID getAssignmentId();
    Instant getAssignedAt();
    UUID getChangeId();
    String getChangeKey();
    String getChangeTitle();
    UUID getActionId();
    String getActionKey();
    String getActionTitle();
}
