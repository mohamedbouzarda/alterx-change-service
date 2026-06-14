package org.dxc.changeservice.change.domain.events;

import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.seedwork.domain.events.AbstractDomainEvent;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain event raised when a Team Lead is assigned to an Action.
 *
 * @author SAADEN Yassin
 */
public class TeamLeadAssignedToActionEvent extends AbstractDomainEvent {
    private final ChangeKey changeKey;
    private final UUID actionId;
    private final TeamLeadId teamLeadId;

    /**
     * Creates a team-lead-assigned event.
     *
     * @param changeId change aggregate identifier
     * @param changeKey change business key
     * @param actionId assigned action identifier
     * @param teamLeadId assigned Team Lead identifier
     * @param occurredOn event occurrence timestamp
     */
    public TeamLeadAssignedToActionEvent(UUID changeId, ChangeKey changeKey,
                                         UUID actionId, TeamLeadId teamLeadId,
                                         Instant occurredOn) {
        super(changeId, occurredOn);
        this.changeKey = changeKey;
        this.actionId = actionId;
        this.teamLeadId = teamLeadId;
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
     * Returns the assigned Team Lead identifier.
     *
     * @return Team Lead identifier
     */
    public TeamLeadId getTeamLeadId() {
        return teamLeadId;
    }

}
