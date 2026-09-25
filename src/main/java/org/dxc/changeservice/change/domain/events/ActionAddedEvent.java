package org.dxc.changeservice.change.domain.events;

import org.dxc.changeservice.change.domain.valueobjects.ActionKey;
import org.dxc.changeservice.shared.domain.events.AbstractDomainEvent;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain event raised when an action is added to a change.
 *
 */
public final class ActionAddedEvent extends AbstractDomainEvent {
    private final UUID actionId;
    private final ActionKey actionKey;

    /**
     * Creates an action-added event with actionKey.
     *
     * @param changeId change aggregate identifier
     * @param actionId added action identifier
     * @param actionKey added action human-readable business key
     * @param occurredOn event occurrence timestamp
     */
    public ActionAddedEvent(UUID changeId, UUID actionId, ActionKey actionKey, Instant occurredOn) {
        super(changeId, occurredOn);
        this.actionId = actionId;
        this.actionKey = actionKey;
    }

    /**
     * Backward-compatible constructor for tests.
     */
    public ActionAddedEvent(UUID changeId, UUID actionId, Instant occurredOn) {
        this(changeId, actionId, null, occurredOn);
    }

    /**
     * Returns the added action identifier.
     *
     * @return action identifier
     */
    public UUID getActionId() {
        return actionId;
    }

    /**
     * Returns the added action business key.
     *
     * @return action business key, or {@code null}
     */
    public ActionKey getActionKey() {
        return actionKey;
    }
}
