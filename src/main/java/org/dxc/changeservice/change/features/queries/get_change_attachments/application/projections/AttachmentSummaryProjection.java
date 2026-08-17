package org.dxc.changeservice.change.features.queries.get_change_attachments.application.projections;

import java.time.Instant;
import java.util.UUID;

/**
 * Flat attachment read model used by the nested attachment collection.
 */
public interface AttachmentSummaryProjection {
    UUID getId();

    String getStoragePath();

    String getName();

    String getExtension();

    Instant getCreatedAt();
}
