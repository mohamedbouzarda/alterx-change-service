package org.dxc.changeservice.change.domain.events;

import org.dxc.changeservice.change.domain.enums.TeamLeadAssignmentReason;
import org.dxc.changeservice.change.domain.valueobjects.ActionKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.shared.domain.events.AbstractDomainEvent;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain event raised when a Team Lead is assigned to an Action.
 *
 */
public class TeamLeadAssignedToActionEvent extends AbstractDomainEvent {
    private final ChangeKey changeKey;
    private final UUID actionId;
    private final ActionKey actionKey;
    private final UUID assignmentId;
    private final UUID previousAssignmentId;
    private final TeamLeadId teamLeadId;
    private final TeamLeadAssignmentReason assignmentReason;

    /**
     * Creates a team-lead-assigned event.
     *
     * @param changeId change aggregate identifier
     * @param changeKey change business key
     * @param actionId assigned action identifier
     * @param actionKey assigned action business key
     * @param teamLeadId assigned Team Lead identifier
     * @param assignmentReason reason the assignment was created
     * @param assignmentId assignment identifier
     * @param previousAssignmentId previous assignment identifier if rework
     * @param occurredOn event occurrence timestamp
     */
    public TeamLeadAssignedToActionEvent(UUID changeId, ChangeKey changeKey,
                                         UUID actionId, ActionKey actionKey, UUID assignmentId,
                                         UUID previousAssignmentId, TeamLeadId teamLeadId,
                                         TeamLeadAssignmentReason assignmentReason,
                                         Instant occurredOn) {
        super(changeId, occurredOn);
        this.changeKey = changeKey;
        this.actionId = actionId;
        this.actionKey = actionKey;
        this.assignmentId = assignmentId;
        this.previousAssignmentId = previousAssignmentId;
        this.teamLeadId = teamLeadId;
        this.assignmentReason = assignmentReason;
    }

    public TeamLeadAssignedToActionEvent(UUID changeId, ChangeKey changeKey,
                                         UUID actionId, UUID assignmentId,
                                         UUID previousAssignmentId, TeamLeadId teamLeadId,
                                         TeamLeadAssignmentReason assignmentReason,
                                         Instant occurredOn) {
        this(changeId, changeKey, actionId, null, assignmentId, previousAssignmentId, teamLeadId, assignmentReason, occurredOn);
    }

    /**
     * Returns the change business key.
     *
     * @return change key
     */
    public ChangeKey getChangeKey() {
        return changeKey;
    }

    /**
     * Returns the assigned action identifier.
     *
     * @return action identifier
     */
    public UUID getActionId() {
        return actionId;
    }

    /**
     * Returns the assigned action business key.
     *
     * @return action business key
     */
    public ActionKey getActionKey() {
        return actionKey;
    }

    /**
     * Returns the assigned Team Lead identifier.
     *
     * @return Team Lead identifier
     */
    public TeamLeadId getTeamLeadId() {
        return teamLeadId;
    }

    public UUID getAssignmentId() {
        return assignmentId;
    }

    public UUID getPreviousAssignmentId() {
        return previousAssignmentId;
    }

    public TeamLeadAssignmentReason getAssignmentReason() {
        return assignmentReason;
    }

}
