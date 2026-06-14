package org.dxc.changeservice.change.domain.events;

import org.dxc.changeservice.seedwork.domain.events.AbstractDomainEvent;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain event raised when an action is added to a change.
 *
 * @author SAADEN Yassin
 */
public final class ActionAddedEvent extends AbstractDomainEvent {
    private final UUID actionId;

    /**
     * Creates an action-added event.
     *
     * @param changeId change aggregate identifier
     * @param actionId added action identifier
     * @param occurredOn event occurrence timestamp
     */
    public ActionAddedEvent(UUID changeId, UUID actionId, Instant occurredOn) {
        super(changeId, occurredOn);
        this.actionId = actionId;
    }

    /**
     * Returns the added action identifier.
     *
     * @return action identifier
     */
    public UUID getActionId() {
        return actionId;
    }
}
