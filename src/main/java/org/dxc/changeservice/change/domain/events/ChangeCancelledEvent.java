package org.dxc.changeservice.change.domain.events;

import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.seedwork.domain.events.AbstractDomainEvent;

import java.time.Instant;
import java.util.UUID;

/**
 Domain event raised when a Change is canceled.
 *
 * @author SAADEN Yassin
 */
public final class ChangeCancelledEvent extends AbstractDomainEvent {
    private final ChangeKey changeKey;
    private final ChangeLeadId cancelledByChangeLeadId;

    /**
     * Creates a change-cancelled event.
     *
     * @param changeId change aggregate identifier
     * @param changeKey change business key
     * @param cancelledByChangeLeadId Change Lead who cancelled the change
     * @param occurredOn event occurrence timestamp
     */
    public ChangeCancelledEvent(UUID changeId,
                                ChangeKey changeKey,
                                ChangeLeadId cancelledByChangeLeadId,
                                Instant occurredOn) {
        super(changeId, occurredOn);
        this.changeKey = changeKey;
        this.cancelledByChangeLeadId = cancelledByChangeLeadId;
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
     * Returns the Change Lead who cancelled the change.
     *
     * @return Change Lead identifier
     */
    public ChangeLeadId getCancelledByUserId() {
        return cancelledByChangeLeadId;
    }
}
