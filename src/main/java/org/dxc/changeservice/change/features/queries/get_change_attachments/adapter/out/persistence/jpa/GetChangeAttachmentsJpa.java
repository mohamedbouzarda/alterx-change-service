package org.dxc.changeservice.change.features.queries.get_change_attachments.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.adapter.out.persistence.jpa.repositories.IAttachmentJpaRepository;
import org.dxc.changeservice.change.features.queries.get_change_attachments.application.projections.AttachmentSummaryProjection;
import org.dxc.changeservice.change.features.queries.get_change_attachments.application.port.out.IGetChangeAttachments;
import org.dxc.changeservice.seedwork.adapter.out.persistence.jpa.utils.JpaSortMapper;
import org.dxc.changeservice.seedwork.query.pagination.PageQuery;
import org.dxc.changeservice.seedwork.query.pagination.PageResult;
import org.dxc.changeservice.seedwork.query.pagination.SortQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

/**
 * JPA read adapter for a Change's attachment metadata.
 */
@Repository
public class GetChangeAttachmentsJpa implements IGetChangeAttachments {

    private static final Map<String, String> ATTACHMENT_SORT_FIELDS = Map.of(
            "createdAt", "createdAt",
            "name", "name",
            "extension", "extension"
    );
    private static final SortQuery DEFAULT_ATTACHMENT_SORT = SortQuery.desc("createdAt");

    private final IAttachmentJpaRepository attachmentJpaRepository;

    public GetChangeAttachmentsJpa(IAttachmentJpaRepository attachmentJpaRepository) {
        this.attachmentJpaRepository = attachmentJpaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<AttachmentSummaryProjection> findByChangeId(UUID changeId, PageQuery pageRequest) {
        Pageable pageable = PageRequest.of(
                pageRequest.pageNumber(),
                pageRequest.pageSize(),
                JpaSortMapper.toSpringSort(pageRequest, ATTACHMENT_SORT_FIELDS, DEFAULT_ATTACHMENT_SORT)
        );
        Page<AttachmentSummaryProjection> page = attachmentJpaRepository.findSummariesByChangeId(changeId, pageable);
        return new PageResult<>(
                page.getContent(),
                pageRequest.pageNumber(),
                pageRequest.pageSize(),
                page.getTotalElements(),
                pageRequest.sorts()
        );
    }
}
