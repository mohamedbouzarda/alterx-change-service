package org.dxc.changeservice.change.domain.events;

import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeClientCampusId;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Title;
import org.dxc.changeservice.seedwork.domain.events.AbstractDomainEvent;

import java.time.Instant;
import java.util.UUID;
import java.util.List;

/**
 Domain event raised when a Change is canceled.
 *
 * @author SAADEN Yassin
 */
public final class ChangeCancelledEvent extends AbstractDomainEvent {
    private final ChangeKey changeKey;
    private final ChangeClientCampusId changeClientCampusId;
    private final Title changeTitle;
    private final ChangeLeadId cancelledByChangeLeadId;
    private final List<TeamLeadId> teamLeadIds;

    /**
     * Creates a change-cancelled event.
     *
     * @param changeId change aggregate identifier
     * @param changeKey change business key
     * @param cancelledByChangeLeadId Change Lead who cancelled the change
     * @param occurredOn event occurrence timestamp
     */
    public ChangeCancelledEvent(UUID changeId,
                                ChangeKey changeKey,
                                ChangeClientCampusId changeClientCampusId,
                                Title changeTitle,
                                ChangeLeadId cancelledByChangeLeadId,
                                List<TeamLeadId> teamLeadIds,
                                Instant occurredOn) {
        super(changeId, occurredOn);
        this.changeKey = changeKey;
        this.changeClientCampusId = changeClientCampusId;
        this.changeTitle = changeTitle;
        this.cancelledByChangeLeadId = cancelledByChangeLeadId;
        this.teamLeadIds = List.copyOf(teamLeadIds);
    }

    public Title getChangeTitle() { return changeTitle; }

    public List<TeamLeadId> getTeamLeadIds() { return teamLeadIds; }

    public ChangeClientCampusId getChangeClientCampusId() {
        return changeClientCampusId;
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
     * Returns the Change Lead who cancelled the change.
     *
     * @return Change Lead identifier
     */
    public ChangeLeadId getCancelledByUserId() {
        return cancelledByChangeLeadId;
    }
}
