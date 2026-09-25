package org.dxc.changeservice.change.domain.events;

import org.dxc.changeservice.change.domain.valueobjects.ActionKey;
import org.dxc.changeservice.shared.domain.events.AbstractDomainEvent;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain event raised when an action is removed from a change.
 *
 */
public final class ActionRemovedEvent extends AbstractDomainEvent {
    private final UUID actionId;
    private final ActionKey actionKey;

    /**
     * Creates an action-removed event with actionKey.
     *
     * @param changeId change aggregate identifier
     * @param actionId removed action identifier
     * @param actionKey removed action business key
     * @param occurredOn event occurrence timestamp
     */
    public ActionRemovedEvent(UUID changeId, UUID actionId, ActionKey actionKey, Instant occurredOn) {
        super(changeId, occurredOn);
        this.actionId = actionId;
        this.actionKey = actionKey;
    }

    /**
     * Backward-compatible constructor for tests.
     */
    public ActionRemovedEvent(UUID changeId, UUID actionId, Instant occurredOn) {
        this(changeId, actionId, null, occurredOn);
    }

    /**
     * Returns the removed action identifier.
     *
     * @return action identifier
     */
    public UUID getActionId() {
        return actionId;
    }

    /**
     * Returns the removed action business key.
     *
     * @return action business key, or {@code null}
     */
    public ActionKey getActionKey() {
        return actionKey;
    }
}
