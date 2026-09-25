package org.dxc.changeservice.change.domain.events;

import org.dxc.changeservice.change.domain.valueobjects.ActionKey;
import org.dxc.changeservice.change.domain.valueobjects.CampusId;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Title;
import org.dxc.changeservice.shared.domain.events.AbstractDomainEvent;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Domain event raised after an action is completed during change execution. */
public final class ActionCompletedEvent extends AbstractDomainEvent {
    private final ChangeKey changeKey;
    private final Title changeTitle;
    private final CampusId clientCampusId;
    private final CampusId ownerCampusId;
    private final ChangeLeadId changeLeadId;
    private final UUID actionId;
    private final ActionKey actionKey;
    private final Title actionTitle;
    private final List<TeamLeadId> teamLeadIds;

    public ActionCompletedEvent(UUID changeId, ChangeKey changeKey, Title changeTitle,
                                CampusId clientCampusId,
                                CampusId ownerCampusId,
                                ChangeLeadId changeLeadId, UUID actionId, ActionKey actionKey, Title actionTitle,
                                List<TeamLeadId> teamLeadIds, Instant occurredOn) {
        super(changeId, occurredOn);
        this.changeKey = changeKey;
        this.changeTitle = changeTitle;
        this.clientCampusId = clientCampusId;
        this.ownerCampusId = ownerCampusId;
        this.changeLeadId = changeLeadId;
        this.actionId = actionId;
        this.actionKey = actionKey;
        this.actionTitle = actionTitle;
        this.teamLeadIds = List.copyOf(teamLeadIds);
    }

    public ActionCompletedEvent(UUID changeId, ChangeKey changeKey, Title changeTitle,
                                CampusId clientCampusId,
                                CampusId ownerCampusId,
                                ChangeLeadId changeLeadId, UUID actionId, Title actionTitle,
                                List<TeamLeadId> teamLeadIds, Instant occurredOn) {
        this(changeId, changeKey, changeTitle, clientCampusId, ownerCampusId, changeLeadId, actionId, null, actionTitle, teamLeadIds, occurredOn);
    }

    public ChangeKey getChangeKey() { return changeKey; }
    public Title getChangeTitle() { return changeTitle; }
    public CampusId getClientCampusId() { return clientCampusId; }
    public CampusId getOwnerCampusId() { return ownerCampusId; }
    public ChangeLeadId getChangeLeadId() { return changeLeadId; }
    public UUID getActionId() { return actionId; }
    public ActionKey getActionKey() { return actionKey; }
    public Title getActionTitle() { return actionTitle; }
    public List<TeamLeadId> getTeamLeadIds() { return teamLeadIds; }
}
