package org.dxc.changeservice.change.domain.events;

import org.dxc.changeservice.change.domain.valueobjects.ChangeClientCampusId;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Title;
import org.dxc.changeservice.seedwork.domain.events.AbstractDomainEvent;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Domain event raised after an action is completed during change execution. */
public final class ActionCompletedEvent extends AbstractDomainEvent {
    private final ChangeKey changeKey;
    private final Title changeTitle;
    private final ChangeClientCampusId changeClientCampusId;
    private final ChangeLeadId changeLeadId;
    private final UUID actionId;
    private final Title actionTitle;
    private final List<TeamLeadId> teamLeadIds;

    public ActionCompletedEvent(UUID changeId, ChangeKey changeKey, Title changeTitle,
                                ChangeClientCampusId changeClientCampusId,
                                ChangeLeadId changeLeadId, UUID actionId, Title actionTitle,
                                List<TeamLeadId> teamLeadIds, Instant occurredOn) {
        super(changeId, occurredOn);
        this.changeKey = changeKey;
        this.changeTitle = changeTitle;
        this.changeClientCampusId = changeClientCampusId;
        this.changeLeadId = changeLeadId;
        this.actionId = actionId;
        this.actionTitle = actionTitle;
        this.teamLeadIds = List.copyOf(teamLeadIds);
    }

    public ChangeKey getChangeKey() { return changeKey; }
    public Title getChangeTitle() { return changeTitle; }
    public ChangeClientCampusId getChangeClientCampusId() { return changeClientCampusId; }
    public ChangeLeadId getChangeLeadId() { return changeLeadId; }
    public UUID getActionId() { return actionId; }
    public Title getActionTitle() { return actionTitle; }
    public List<TeamLeadId> getTeamLeadIds() { return teamLeadIds; }
}
