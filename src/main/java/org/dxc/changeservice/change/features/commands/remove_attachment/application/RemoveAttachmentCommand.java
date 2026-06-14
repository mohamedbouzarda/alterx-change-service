package org.dxc.changeservice.change.features.commands.remove_attachment.application;

import java.util.UUID;

/**
 * Command payload for the remove attachment use case.
 *
 * @author SAADEN Yassin
 */
public record RemoveAttachmentCommand(
        UUID changeId,
        String changeLeadId,
        UUID attachmentId
) {
}
