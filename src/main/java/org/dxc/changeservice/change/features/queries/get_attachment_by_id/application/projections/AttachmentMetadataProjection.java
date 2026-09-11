package org.dxc.changeservice.change.features.queries.get_attachment_by_id.application.projections;

import java.util.UUID;

/**
 * Flat read projection for an attachment's storage and filename metadata.
 */
public interface AttachmentMetadataProjection {
    UUID getId();

    String getName();

    String getExtension();

    String getStoragePath();

    default String getFilename() {
        return getName() + "." + getExtension();
    }
}
