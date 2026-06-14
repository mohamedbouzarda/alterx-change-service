package org.dxc.changeservice.change.features.commands.remove_attachment.application;

import java.util.UUID;

/**
 * Command payload for the remove attachment use case.
 *
 * @param changeId change aggregate identifier
 * @param changeLeadId Change Lead identifier
 * @param attachmentId attachment identifier
 * @author SAADEN Yassin
 *
 */
public record RemoveAttachmentCommand(
        UUID changeId,
        String changeLeadId,
        UUID attachmentId
) {
}
