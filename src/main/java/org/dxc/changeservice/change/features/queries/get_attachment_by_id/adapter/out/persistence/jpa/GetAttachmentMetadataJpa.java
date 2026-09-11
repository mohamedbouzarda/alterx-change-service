package org.dxc.changeservice.change.features.queries.get_attachment_by_id.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.adapter.out.persistence.jpa.repositories.IAttachmentJpaRepository;
import org.dxc.changeservice.change.features.queries.get_attachment_by_id.application.port.out.IGetAttachmentMetadata;
import org.dxc.changeservice.change.features.queries.get_attachment_by_id.application.projections.AttachmentMetadataProjection;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * JPA adapter for retrieving attachment metadata for download URL generation.
 */
@Repository
public class GetAttachmentMetadataJpa implements IGetAttachmentMetadata {

    private final IAttachmentJpaRepository attachmentJpaRepository;

    public GetAttachmentMetadataJpa(IAttachmentJpaRepository attachmentJpaRepository) {
        this.attachmentJpaRepository = attachmentJpaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AttachmentMetadataProjection> findByChangeIdAndAttachmentId(UUID changeId, UUID attachmentId) {
        return attachmentJpaRepository.findMetadataByChangeIdAndAttachmentId(changeId, attachmentId);
    }
}
