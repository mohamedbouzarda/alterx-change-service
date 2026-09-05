package org.dxc.changeservice.change.features.commands.add_attachment.adapter.in.web;

import java.util.UUID;

/**
 * HTTP response payload for an uploaded attachment.
 *
 * @param attachmentId identifier of the uploaded attachment
 */
public record AddAttachmentResponse(UUID attachmentId) {
}
