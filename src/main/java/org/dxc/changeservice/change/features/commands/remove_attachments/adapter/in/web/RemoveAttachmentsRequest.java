package org.dxc.changeservice.change.features.commands.remove_attachments.adapter.in.web;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

/**
 * Inbound adapter request payload for removing change attachments in bulk.
 *
 * @param attachmentIds list of attachment identifiers to remove
 */
public record RemoveAttachmentsRequest(
        @NotEmpty(message = "You must provide at least one attachment ID.")
        List<@NotNull(message = "Attachment ID must not be null.") UUID> attachmentIds
) {
}
