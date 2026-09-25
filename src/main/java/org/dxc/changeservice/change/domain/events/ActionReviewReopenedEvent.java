package org.dxc.changeservice.change.domain.events;

import org.dxc.changeservice.change.domain.valueobjects.ActionKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.shared.domain.events.AbstractDomainEvent;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Raised when editing an Action automatically opens a new review cycle. */
public final class ActionReviewReopenedEvent extends AbstractDomainEvent {
    private final ChangeKey changeKey;
    private final UUID actionId;
    private final ActionKey actionKey;
    private final List<TeamLeadId> pendingTeamLeadIds;

    public ActionReviewReopenedEvent(UUID changeId,
                                     ChangeKey changeKey,
                                     UUID actionId,
                                     ActionKey actionKey,
                                     List<TeamLeadId> pendingTeamLeadIds,
                                     Instant occurredOn) {
        super(changeId, occurredOn);
        if (pendingTeamLeadIds.isEmpty()) {
            throw new IllegalArgumentException("At least one pending Team Lead is required.");
        }
        this.changeKey = changeKey;
        this.actionId = actionId;
        this.actionKey = actionKey;
        this.pendingTeamLeadIds = List.copyOf(pendingTeamLeadIds);
    }

    public ActionReviewReopenedEvent(UUID changeId,
                                     ChangeKey changeKey,
                                     UUID actionId,
                                     List<TeamLeadId> pendingTeamLeadIds,
                                     Instant occurredOn) {
        this(changeId, changeKey, actionId, null, pendingTeamLeadIds, occurredOn);
    }

    public ChangeKey getChangeKey() {
        return changeKey;
    }

    public UUID getActionId() {
        return actionId;
    }

    public ActionKey getActionKey() {
        return actionKey;
    }

    public List<TeamLeadId> getPendingTeamLeadIds() {
        return pendingTeamLeadIds;
    }
}
