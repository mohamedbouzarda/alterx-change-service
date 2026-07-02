package org.dxc.changeservice.change.domain.events;

import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeClientCampusId;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Title;
import org.dxc.changeservice.seedwork.domain.events.AbstractDomainEvent;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain event raised when the scheduler service confirms a schedule for a change.
 *
 * @author SAADEN Yassin
 */
public final class ChangeScheduledEvent extends AbstractDomainEvent {

    private final ChangeKey changeKey;
    private final Title changeTitle;
    private final ChangeClientCampusId changeClientCampusId;
    private final ChangeLeadId changeLeadId;
    private final String scheduleId;

    /**
     * Creates a change-scheduled event.
     *
     * @param changeId change aggregate identifier
     * @param changeKey change business key
     * @param scheduleId external schedule identifier
     * @param occurredOn event occurrence timestamp
     */
    public ChangeScheduledEvent(UUID changeId, ChangeKey changeKey, Title changeTitle,
                                ChangeClientCampusId changeClientCampusId,
                                ChangeLeadId changeLeadId, String scheduleId, Instant occurredOn) {
        super(changeId, occurredOn);
        this.changeKey = changeKey;
        this.changeTitle = changeTitle;
        this.changeClientCampusId = changeClientCampusId;
        this.changeLeadId = changeLeadId;
        this.scheduleId = scheduleId;
    }

    public Title getChangeTitle() { return changeTitle; }
    public ChangeClientCampusId getChangeClientCampusId() { return changeClientCampusId; }
    public ChangeLeadId getChangeLeadId() { return changeLeadId; }

    /**
     * Returns the change business key.
     *
     * @return change key
     */
    public ChangeKey getChangeKey() {
        return changeKey;
    }

    /**
     * Returns the external schedule identifier.
     *
     * @return schedule identifier
     */
    public String getScheduleId() {
        return scheduleId;
    }

}
