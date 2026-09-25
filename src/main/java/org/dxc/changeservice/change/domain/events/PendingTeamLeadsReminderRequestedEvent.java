package org.dxc.changeservice.change.domain.events;

import org.dxc.changeservice.change.domain.valueobjects.ActionKey;
import org.dxc.changeservice.change.domain.valueobjects.CampusId;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Title;
import org.dxc.changeservice.shared.domain.events.AbstractDomainEvent;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Domain event raised when the Change Lead explicitly requests a bulk notification to all Team Leads
 * who currently have a pending review assignment on this Change.
 *
 */
public final class PendingTeamLeadsReminderRequestedEvent extends AbstractDomainEvent {

    /**
     * A single pending assignment carried by this event.
     * Immutable by design — records are value objects.
     *
     * @param actionId   the UUID of the Action the Team Lead must review
     * @param actionKey  the human-readable business key of the Action
     * @param actionTitle the Title of the Action
     * @param teamLeadId the cross-service identity reference of the assigned Team Lead
     */
    public record PendingAssignment(UUID actionId, ActionKey actionKey, Title actionTitle, TeamLeadId teamLeadId) {
        public PendingAssignment(UUID actionId, Title actionTitle, TeamLeadId teamLeadId) {
            this(actionId, null, actionTitle, teamLeadId);
        }
    }

    private final ChangeKey changeKey;
    private final Title changeTitle;
    private final CampusId clientCampusId;
    private final CampusId ownerCampusId;

    /**
     * The list of all currently pending (actionId, teamLeadId) pairs at the moment
     * this notification was requested. Never null, never empty.
     */
    private final List<PendingAssignment> pendingAssignments;

    /**
     * Creates a bulk Team Lead notification request event.
     *
     * @param changeId change aggregate identifier
     * @param changeKey change business key
     * @param pendingAssignments pending action/team-lead pairs to notify
     * @param changeTitle change title
     * @param clientCampusId client campus identifier
     * @param ownerCampusId owner campus identifier
     * @param occurredOn event occurrence timestamp
     */
    public PendingTeamLeadsReminderRequestedEvent(UUID changeId,
                                                  ChangeKey changeKey,
                                                  Title changeTitle,
                                                  CampusId clientCampusId,
                                                  CampusId ownerCampusId,
                                                  List<PendingAssignment> pendingAssignments,
                                                  Instant occurredOn) {
        super(changeId, occurredOn);
        this.changeKey = changeKey;
        this.changeTitle = changeTitle;
        this.clientCampusId = clientCampusId;
        this.ownerCampusId = ownerCampusId;
        this.pendingAssignments = List.copyOf(pendingAssignments);
    }

    public Title getChangeTitle() { return changeTitle; }
    public CampusId getClientCampusId() { return clientCampusId; }
    public CampusId getOwnerCampusId() { return ownerCampusId; }

    /**
     * Returns the change business key.
     *
     * @return change key
     */
    public ChangeKey getChangeKey() {
        return changeKey;
    }


    /**
     * Returns the pending assignment pairs to notify.
     *
     * @return immutable pending-assignment list
     */
    public List<PendingAssignment> getPendingAssignments() {
        return pendingAssignments;
    }


}
