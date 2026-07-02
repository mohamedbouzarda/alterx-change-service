package org.dxc.changeservice.change.domain.events;

import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.domain.valueobjects.ChangeClientCampusId;
import org.dxc.changeservice.change.domain.valueobjects.Title;
import org.dxc.changeservice.seedwork.domain.events.AbstractDomainEvent;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Domain event raised when the Change Lead explicitly requests a bulk notification to all Team Leads
 * who currently have a pending review assignment on this Change.
 *
 * @author SAADEN Yassin
 */
public final class PendingTeamLeadsReminderRequestedEvent extends AbstractDomainEvent {

    /**
     * A single pending assignment carried by this event.
     * Immutable by design — records are value objects.
     *
     * @param actionId   the UUID of the Action the Team Lead must review
     * @param teamLeadId the cross-service identity reference of the assigned Team Lead
     */
    public record PendingAssignment(UUID actionId, Title actionTitle, TeamLeadId teamLeadId) {
    }

    private final ChangeKey changeKey;
    private final Title changeTitle;
    private final ChangeClientCampusId changeClientCampusId;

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
     * @param occurredOn event occurrence timestamp
     */
    public PendingTeamLeadsReminderRequestedEvent(UUID changeId,
                                               ChangeKey changeKey,
                                               Title changeTitle,
                                               ChangeClientCampusId changeClientCampusId,
                                               List<PendingAssignment> pendingAssignments,
                                               Instant occurredOn) {
        super(changeId, occurredOn);
        this.changeKey = changeKey;
        this.changeTitle = changeTitle;
        this.changeClientCampusId = changeClientCampusId;
        this.pendingAssignments = List.copyOf(pendingAssignments);
    }

    public Title getChangeTitle() { return changeTitle; }
    public ChangeClientCampusId getChangeClientCampusId() { return changeClientCampusId; }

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
