package org.dxc.changeservice.change.features.queries.get_attachment_by_id.application;

import org.dxc.changeservice.change.features.queries.get_attachment_by_id.application.port.in.IGetAttachmentByIdHandler;
import org.dxc.changeservice.change.features.queries.get_attachment_by_id.application.port.out.IGetAttachmentMetadata;
import org.dxc.changeservice.change.features.queries.get_attachment_by_id.application.projections.AttachmentMetadataProjection;
import org.dxc.changeservice.change.features.queries.shared.application.ports.out.IChangeExistence;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.shared.application.ports.out.IFileStorage;

import java.time.Duration;

/**
 * Handles generating a signed, time-limited object-storage download URL for an attachment by ID.
 * <p>
 * Framework-free application handler adhering strictly to hexagonal architecture.
 */
public class GetAttachmentByIdHandler implements IGetAttachmentByIdHandler {

    private static final Duration DEFAULT_DOWNLOAD_URL_EXPIRY = Duration.ofMinutes(15);

    private final IChangeExistence changeExistence;
    private final IGetAttachmentMetadata getAttachmentMetadata;
    private final IFileStorage fileStorage;

    public GetAttachmentByIdHandler(
            IChangeExistence changeExistence,
            IGetAttachmentMetadata getAttachmentMetadata,
            IFileStorage fileStorage
    ) {
        this.changeExistence = changeExistence;
        this.getAttachmentMetadata = getAttachmentMetadata;
        this.fileStorage = fileStorage;
    }

    @Override
    public String handle(GetAttachmentByIdQuery query) {
        if (!changeExistence.existsById(query.changeId())) {
            throw new ResourceNotFoundException("Change", query.changeId());
        }

        AttachmentMetadataProjection metadata = getAttachmentMetadata
                .findByChangeIdAndAttachmentId(query.changeId(), query.attachmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Attachment", query.attachmentId()));

        return fileStorage.generatePresignedDownloadUrl(
                metadata.getStoragePath(),
                metadata.getFilename(),
                DEFAULT_DOWNLOAD_URL_EXPIRY
        );
    }
}
