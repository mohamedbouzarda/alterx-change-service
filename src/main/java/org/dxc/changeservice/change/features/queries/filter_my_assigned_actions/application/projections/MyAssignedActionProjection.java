package org.dxc.changeservice.change.features.queries.filter_my_assigned_actions.application.projections;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.RiskLevel;

import java.time.Instant;
import java.util.UUID;

/**
 * Flat projection of an approved review assignment with its Action and Change identity and state.
 */
public interface MyAssignedActionProjection {
    UUID getAssignmentId();

    Instant getAssignedAt();

    UUID getChangeId();

    String getChangeKey();

    String getChangeTitle();

    ChangeStatus getChangeStatus();

    RiskLevel getRiskLevel();

    UUID getActionId();

    String getActionKey();

    String getActionTitle();

    ActionStatus getActionStatus();
}
