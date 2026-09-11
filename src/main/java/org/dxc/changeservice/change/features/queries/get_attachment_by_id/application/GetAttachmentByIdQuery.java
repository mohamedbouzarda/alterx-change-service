package org.dxc.changeservice.change.features.queries.get_attachment_by_id.application;

import java.util.UUID;

/**
 * Query criteria for obtaining an attachment's signed download URL.
 *
 * @param changeId parent change identifier
 * @param attachmentId attachment identifier
 */
public record GetAttachmentByIdQuery(UUID changeId, UUID attachmentId) {}
