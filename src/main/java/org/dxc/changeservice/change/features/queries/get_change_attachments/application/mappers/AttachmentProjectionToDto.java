package org.dxc.changeservice.change.features.queries.get_change_attachments.application.mappers;

import org.dxc.changeservice.change.features.queries.get_change_attachments.application.dtos.AttachmentResponse;
import org.dxc.changeservice.change.features.queries.get_change_attachments.application.projections.AttachmentSummaryProjection;

/**
 * Maps flat attachment read models without exposing object-storage paths.
 */
public final class AttachmentProjectionToDto {

    private AttachmentProjectionToDto() {
    }

    public static AttachmentResponse toResponse(AttachmentSummaryProjection projection) {
        return new AttachmentResponse(
                projection.getId(),
                filenameFrom(projection.getStoragePath()),
                projection.getName(),
                projection.getExtension()
        );
    }

    private static String filenameFrom(String storagePath) {
        int separatorIndex = storagePath.lastIndexOf('/');
        return separatorIndex < 0 ? storagePath : storagePath.substring(separatorIndex + 1);
    }
}
