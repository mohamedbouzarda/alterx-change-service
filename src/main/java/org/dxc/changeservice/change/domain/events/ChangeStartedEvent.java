package org.dxc.changeservice.change.domain.events;

import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.ChangeClientCampusId;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Title;
import org.dxc.changeservice.seedwork.domain.events.AbstractDomainEvent;

import java.time.Instant;
import java.util.UUID;
import java.util.List;

/**
 * Fired when execution begins (clock hits start time).
 *
 * @author SAADEN Yassin
 */
public final class ChangeStartedEvent extends AbstractDomainEvent {

    private final ChangeKey changeKey;
    private final Title title;
    private final ChangeLeadId changeLeadId;
    private final ChangeClientCampusId changeClientCampusId;
    private final List<TeamLeadId> teamLeadIds;

    /**
     * Creates a change-started event.
     *
     * @param changeId change aggregate identifier
     * @param changeKey change business key
     * @param title change title
     * @param changeLeadId Change Lead responsible for the change
     * @param occurredOn event occurrence timestamp
     */
    public ChangeStartedEvent(UUID changeId, ChangeKey changeKey,
                              Title title, ChangeClientCampusId changeClientCampusId,
                              ChangeLeadId changeLeadId, List<TeamLeadId> teamLeadIds,
                              Instant occurredOn) {
        super(changeId, occurredOn);
        this.changeKey = changeKey;
        this.title = title;
        this.changeClientCampusId = changeClientCampusId;
        this.changeLeadId = changeLeadId;
        this.teamLeadIds = List.copyOf(teamLeadIds);
    }

    public ChangeClientCampusId getChangeClientCampusId() { return changeClientCampusId; }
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

    /**
     * Returns the Change Lead responsible for the change.
     *
     * @return Change Lead identifier
     */
    public ChangeLeadId getChangeLeadId() {
        return changeLeadId;
    }

}
