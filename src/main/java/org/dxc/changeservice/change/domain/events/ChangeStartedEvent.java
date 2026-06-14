package org.dxc.changeservice.change.domain.events;

import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Title;
import org.dxc.changeservice.seedwork.domain.events.AbstractDomainEvent;

import java.time.Instant;
import java.util.UUID;

/**
 * Fired when execution begins (clock hits start time).
 *
 * @author SAADEN Yassin
 */
public final class ChangeStartedEvent extends AbstractDomainEvent {

    private final ChangeKey changeKey;
    private final Title title;         // added — Notification Service personalizes messages
    private final ChangeLeadId changeLeadId;  // added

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
                              Title title, ChangeLeadId changeLeadId,
                              Instant occurredOn) {
        super(changeId, occurredOn);
        this.changeKey = changeKey;
        this.title = title;
        this.changeLeadId = changeLeadId;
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
