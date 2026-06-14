package org.dxc.changeservice.change.domain.events;

import org.dxc.changeservice.seedwork.domain.events.AbstractDomainEvent;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain event raised when an attachment is removed from a change.
 *
 * @author SAADEN Yassin
 */
public final class AttachmentRemovedEvent extends AbstractDomainEvent {
    private final UUID attachmentId;

    /**
     * Creates an attachment-removed event.
     *
     * @param changeId change aggregate identifier
     * @param attachmentId removed attachment identifier
     * @param occurredOn event occurrence timestamp
     */
    public AttachmentRemovedEvent(UUID changeId, UUID attachmentId, Instant occurredOn) {
        super(changeId, occurredOn);
        this.attachmentId = attachmentId;
    }

    /**
     * Returns the removed attachment identifier.
     *
     * @return attachment identifier
     */
    public UUID getAttachmentId() {
        return attachmentId;
    }

}
