package org.dxc.changeservice.change.domain.events;

import org.dxc.changeservice.seedwork.domain.events.AbstractDomainEvent;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain event raised when an attachment is added to a change.
 *
 * @author SAADEN Yassin
 */
public final class AttachmentAddedEvent extends AbstractDomainEvent {
    private final UUID attachmentId;

    /**
     * Creates an attachment-added event.
     *
     * @param changeId change aggregate identifier
     * @param attachmentId added attachment identifier
     * @param occurredOn event occurrence timestamp
     */
    public AttachmentAddedEvent(UUID changeId, UUID attachmentId, Instant occurredOn) {
        super(changeId, occurredOn);
        this.attachmentId = attachmentId;
    }

    /**
     * Returns the added attachment identifier.
     *
     * @return attachment identifier
     */
    public UUID getAttachmentId() {
        return attachmentId;
    }
}
