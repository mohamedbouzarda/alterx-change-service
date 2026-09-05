package org.dxc.changeservice.change.features.commands.add_attachments.adapter.in.web;

import java.util.List;
import java.util.UUID;

/**
 * HTTP response payload for bulk-uploaded attachments.
 *
 * @param attachmentIds identifiers of the uploaded attachments
 */
public record AddAttachmentsResponse(List<UUID> attachmentIds) {
    public AddAttachmentsResponse {
        if (attachmentIds != null) {
            attachmentIds = List.copyOf(attachmentIds);
        }
    }
}
