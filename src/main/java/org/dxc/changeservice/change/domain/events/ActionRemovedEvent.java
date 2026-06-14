package org.dxc.changeservice.change.domain.events;

import org.dxc.changeservice.seedwork.domain.events.AbstractDomainEvent;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain event raised when an action is removed from a change.
 *
 * @author SAADEN Yassin
 */
public final class ActionRemovedEvent extends AbstractDomainEvent {
    private final UUID actionId;

    /**
     * Creates an action-removed event.
     *
     * @param changeId change aggregate identifier
     * @param actionId removed action identifier
     * @param occurredOn event occurrence timestamp
     */
    public ActionRemovedEvent(UUID changeId, UUID actionId, Instant occurredOn) {
        super(changeId, occurredOn);
        this.actionId = actionId;
    }

    /**
     * Returns the removed action identifier.
     *
     * @return action identifier
     */
    public UUID getActionId() {
        return actionId;
    }

}
