package org.dxc.changeservice.change.features.commands.remove_attachments.application;

import java.util.List;
import java.util.UUID;

/**
 * Command payload for removing multiple change attachments in bulk.
 *
 * @param changeId change aggregate identifier
 * @param changeLeadId authenticated user identifier requesting removal
 * @param attachmentIds list of attachment identifiers to remove
 */
public record RemoveAttachmentsCommand(
        UUID changeId,
        String changeLeadId,
        List<UUID> attachmentIds
) {
}
