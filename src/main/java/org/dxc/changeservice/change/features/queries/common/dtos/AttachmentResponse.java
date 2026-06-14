package org.dxc.changeservice.change.features.queries.common.dtos;

import java.util.UUID;

/**
 * storagePath is intentionally excluded — clients never access MinIO directly.
 * File download goes through a presigned-URL endpoint.
 *
 * @author SAADEN Yassin
 */
public record AttachmentResponse(
        UUID id,
        String filename,    // "spec.pdf"
        String name,        // "spec"
        String extension    // "pdf"
) {}