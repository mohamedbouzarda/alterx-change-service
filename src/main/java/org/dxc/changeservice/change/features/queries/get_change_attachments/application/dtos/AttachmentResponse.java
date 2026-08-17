package org.dxc.changeservice.change.features.queries.get_change_attachments.application.dtos;

import java.util.UUID;

/**
 * storagePath is intentionally excluded — clients never access object storage directly.
 * File download goes through a presigned-URL endpoint.
 *
 * @param id resource identifier
 * @param filename stored file name
 * @param name attachment display name
 * @param extension attachment file extension
 */
public record AttachmentResponse(
        UUID id,
        String filename,    // "spec.pdf"
        String name,        // "spec"
        String extension    // "pdf"
) {}
