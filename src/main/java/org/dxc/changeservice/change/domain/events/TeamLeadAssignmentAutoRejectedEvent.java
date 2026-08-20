package org.dxc.changeservice.change.domain.events;

import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.CampusId;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Title;
import org.dxc.changeservice.seedwork.domain.events.AbstractDomainEvent;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain event raised when a Team Lead assignment is auto-rejected after the review SLA timeout.
 *
 */
public class TeamLeadAssignmentAutoRejectedEvent extends AbstractDomainEvent {

    private final ChangeKey changeKey;
    private final Title changeTitle;
    private final CampusId clientCampusId;
    private final CampusId ownerCampusId;
    private final ChangeLeadId changeLeadId;
    private final UUID actionId;
    private final Title actionTitle;
    private final TeamLeadId teamLeadId;
    private final String reason;

    /**
     * Creates a team-lead-assignment-auto-rejected event.
     *
     * @param changeId change aggregate identifier
     * @param changeKey change business key
     * @param changeTitle change title
     * @param changeLeadId Change Lead identifier
     * @param actionId action identifier
     * @param actionTitle action title
     * @param teamLeadId Team Lead whose assignment was auto-rejected
     * @param reason auto-rejection reason
     * @param clientCampusId client campus identifier
     * @param ownerCampusId owner campus identifier
     * @param occurredOn event occurrence timestamp
     */
    public TeamLeadAssignmentAutoRejectedEvent(UUID changeId,
                                               ChangeKey changeKey,
                                               Title changeTitle,
                                               CampusId clientCampusId,
                                               CampusId ownerCampusId,
                                               ChangeLeadId changeLeadId,
                                               UUID actionId,
                                               Title actionTitle,
                                               TeamLeadId teamLeadId,
                                               String reason,
                                               Instant occurredOn) {
        super(changeId, occurredOn);
        this.changeKey = changeKey;
        this.changeTitle = changeTitle;
        this.clientCampusId = clientCampusId;
        this.ownerCampusId = ownerCampusId;
        this.changeLeadId = changeLeadId;
        this.actionId = actionId;
        this.actionTitle = actionTitle;
        this.teamLeadId = teamLeadId;
        this.reason = reason;
    }

    public CampusId getClientCampusId() {
        return clientCampusId;
    }

    public CampusId getOwnerCampusId() {
        return ownerCampusId;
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
     * Returns the change title.
     *
     * @return change title
     */
    public Title getChangeTitle() {
        return changeTitle;
    }

    /**
     * Returns the Change Lead identifier.
     *
     * @return Change Lead identifier
     */
    public ChangeLeadId getChangeLeadId() {
        return changeLeadId;
    }

    /**
     * Returns the action identifier.
     *
     * @return action identifier
     */
    public UUID getActionId() {
        return actionId;
    }

    /**
     * Returns the action title.
     *
     * @return action title
     */
    public Title getActionTitle() {
        return actionTitle;
    }

    /**
     * Returns the Team Lead whose assignment was auto-rejected.
     *
     * @return Team Lead identifier
     */
    public TeamLeadId getTeamLeadId() {
        return teamLeadId;
    }

    /**
     * Returns the auto-rejection reason.
     *
     * @return auto-rejection reason
     */
    public String getReason() {
        return reason;
    }
}
