package org.dxc.changeservice.change.adapter.out.persistence.jpa.repositories;

import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.AttachmentJpaEntity;
import org.dxc.changeservice.change.features.queries.get_change_attachments.application.projections.AttachmentSummaryProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

/**
 * Read-only repository for attachment metadata queries.
 */
public interface IAttachmentJpaRepository extends JpaRepository<AttachmentJpaEntity, UUID> {

    @Query("""
            SELECT
                a.id          AS id,
                a.storagePath AS storagePath,
                a.name        AS name,
                a.extension   AS extension,
                a.createdAt   AS createdAt
            FROM AttachmentJpaEntity a
            WHERE a.change.id = :changeId
              AND a.change.isDeleted = false
              AND a.isDeleted = false
            """)
    Page<AttachmentSummaryProjection> findSummariesByChangeId(
            @Param("changeId") UUID changeId,
            Pageable pageable
    );

    @Query("""
            SELECT
                a.id          AS id,
                a.name        AS name,
                a.extension   AS extension,
                a.storagePath AS storagePath
            FROM AttachmentJpaEntity a
            WHERE a.id = :attachmentId
              AND a.change.id = :changeId
              AND a.change.isDeleted = false
              AND a.isDeleted = false
            """)
    java.util.Optional<org.dxc.changeservice.change.features.queries.get_attachment_by_id.application.projections.AttachmentMetadataProjection> findMetadataByChangeIdAndAttachmentId(
            @Param("changeId") UUID changeId,
            @Param("attachmentId") UUID attachmentId
    );
}
