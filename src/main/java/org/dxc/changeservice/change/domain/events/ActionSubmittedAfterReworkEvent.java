package org.dxc.changeservice.change.domain.events;

import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.seedwork.domain.events.AbstractDomainEvent;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Domain event raised when an edited Action is submitted after rework.
 */
public final class ActionSubmittedAfterReworkEvent extends AbstractDomainEvent {
    private final ChangeKey changeKey;
    private final UUID actionId;
    private final List<TeamLeadId> pendingTeamLeadIds;

    public ActionSubmittedAfterReworkEvent(UUID changeId,
                                                   ChangeKey changeKey,
                                                   UUID actionId,
                                                   List<TeamLeadId> pendingTeamLeadIds,
                                                   Instant occurredOn) {
        super(changeId, occurredOn);
        if (pendingTeamLeadIds.isEmpty())
            throw new IllegalArgumentException("At least one pending Team Lead is required.");
        this.changeKey = changeKey;
        this.actionId = actionId;
        this.pendingTeamLeadIds = List.copyOf(pendingTeamLeadIds);
    }

    public ChangeKey getChangeKey() {
        return changeKey;
    }

    public UUID getActionId() {
        return actionId;
    }

    public List<TeamLeadId> getPendingTeamLeadIds() {
        return pendingTeamLeadIds;
    }
}
