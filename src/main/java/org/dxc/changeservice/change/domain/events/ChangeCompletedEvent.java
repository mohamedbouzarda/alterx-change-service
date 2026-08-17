package org.dxc.changeservice.change.domain.events;

import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.CampusId;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Title;
import org.dxc.changeservice.seedwork.domain.events.AbstractDomainEvent;

import java.time.Instant;
import java.util.UUID;
import java.util.List;

/**
 * Domain event raised when a change is completed after all actions are done.
 *
 */
public final class ChangeCompletedEvent extends AbstractDomainEvent {

    private final ChangeKey changeKey;
    private final Title title;
    private final CampusId clientCampusId;
    private final CampusId ownerCampusId;
    private final ChangeLeadId changeLeadId;
    private final List<TeamLeadId> teamLeadIds;

    /**
     * Creates a change-completed event.
     *
     * @param changeId change aggregate identifier
     * @param changeKey change business key
     * @param title change title
     * @param occurredOn event occurrence timestamp
     */
    public ChangeCompletedEvent(UUID changeId, ChangeKey changeKey, Title title,
                                CampusId clientCampusId,
                                CampusId ownerCampusId,
                                ChangeLeadId changeLeadId, List<TeamLeadId> teamLeadIds,
                                Instant occurredOn) {
        super(changeId, occurredOn);
        this.changeKey = changeKey;
        this.title = title;
        this.clientCampusId = clientCampusId;
        this.ownerCampusId = ownerCampusId;
        this.changeLeadId = changeLeadId;
        this.teamLeadIds = List.copyOf(teamLeadIds);
    }

    public CampusId getClientCampusId() { return clientCampusId; }
    public CampusId getOwnerCampusId() { return ownerCampusId; }
    public ChangeLeadId getChangeLeadId() { return changeLeadId; }
    public List<TeamLeadId> getTeamLeadIds() { return teamLeadIds; }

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
     * @return title
     */
    public Title getTitle() {
        return title;
    }

}
