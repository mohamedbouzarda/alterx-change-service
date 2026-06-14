package org.dxc.changeservice.change.domain.events;

import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.Title;
import org.dxc.changeservice.seedwork.domain.events.AbstractDomainEvent;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain event raised when a change is completed after all actions are done.
 *
 * @author SAADEN Yassin
 */
public final class ChangeCompletedEvent extends AbstractDomainEvent {

    private final ChangeKey changeKey;
    private final Title title;  // added — Notification Service and dashboards need the title

    /**
     * Creates a change-completed event.
     *
     * @param changeId change aggregate identifier
     * @param changeKey change business key
     * @param title change title
     * @param occurredOn event occurrence timestamp
     */
    public ChangeCompletedEvent(UUID changeId, ChangeKey changeKey, Title title, Instant occurredOn) {
        super(changeId, occurredOn);
        this.changeKey = changeKey;
        this.title = title;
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

}
