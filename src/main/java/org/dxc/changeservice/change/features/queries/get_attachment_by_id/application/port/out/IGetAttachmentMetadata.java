package org.dxc.changeservice.change.features.queries.get_attachment_by_id.application.port.out;

import org.dxc.changeservice.change.features.queries.get_attachment_by_id.application.projections.AttachmentMetadataProjection;

import java.util.Optional;
import java.util.UUID;

/**
 * Output port for retrieving attachment storage and filename metadata.
 */
public interface IGetAttachmentMetadata {
    Optional<AttachmentMetadataProjection> findByChangeIdAndAttachmentId(UUID changeId, UUID attachmentId);
}
