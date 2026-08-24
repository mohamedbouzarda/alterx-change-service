package org.dxc.changeservice.change.features.queries.get_change_attachments.application.port.out;

import org.dxc.changeservice.change.features.queries.get_change_attachments.application.projections.AttachmentSummaryProjection;
import org.dxc.changeservice.seedwork.pagination.PageQuery;
import org.dxc.changeservice.seedwork.pagination.PageResult;

import java.util.UUID;

/**
 * Read-side port for attachment metadata.
 */
public interface IGetChangeAttachments {
    PageResult<AttachmentSummaryProjection> findByChangeId(UUID changeId, PageQuery pageRequest);
}
