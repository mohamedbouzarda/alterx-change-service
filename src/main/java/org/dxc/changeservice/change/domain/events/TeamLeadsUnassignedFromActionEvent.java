package org.dxc.changeservice.change.domain.events;

import org.dxc.changeservice.change.domain.valueobjects.ActionKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.shared.domain.events.AbstractDomainEvent;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Domain event raised when one or more pending Team Leads are unassigned from an Action.
 *
 * <p>This is a domain-only event representing a rollback of a mistaken or cancelled
 * assignment during the team review phase. It does not produce an external integration event.</p>
 */
public final class TeamLeadsUnassignedFromActionEvent extends AbstractDomainEvent {
    private final ChangeKey changeKey;
    private final UUID actionId;
    private final ActionKey actionKey;
    private final List<TeamLeadId> unassignedTeamLeadIds;

    public TeamLeadsUnassignedFromActionEvent(UUID changeId,
                                             ChangeKey changeKey,
                                             UUID actionId,
                                             ActionKey actionKey,
                                             List<TeamLeadId> unassignedTeamLeadIds,
                                             Instant occurredOn) {
        super(changeId, occurredOn);
        if (unassignedTeamLeadIds == null || unassignedTeamLeadIds.isEmpty()) {
            throw new IllegalArgumentException("At least one unassigned Team Lead is required.");
        }
        this.changeKey = changeKey;
        this.actionId = actionId;
        this.actionKey = actionKey;
        this.unassignedTeamLeadIds = List.copyOf(unassignedTeamLeadIds);
    }

    public TeamLeadsUnassignedFromActionEvent(UUID changeId,
                                             ChangeKey changeKey,
                                             UUID actionId,
                                             List<TeamLeadId> unassignedTeamLeadIds,
                                             Instant occurredOn) {
        this(changeId, changeKey, actionId, null, unassignedTeamLeadIds, occurredOn);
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

    public List<TeamLeadId> getUnassignedTeamLeadIds() {
        return unassignedTeamLeadIds;
    }
}
