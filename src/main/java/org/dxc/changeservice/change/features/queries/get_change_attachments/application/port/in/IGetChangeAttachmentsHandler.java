package org.dxc.changeservice.change.features.queries.get_change_attachments.application.port.in;

import org.dxc.changeservice.change.features.queries.get_change_attachments.application.dtos.AttachmentResponse;
import org.dxc.changeservice.change.features.queries.get_change_attachments.application.GetChangeAttachmentsQuery;
import org.dxc.changeservice.shared.application.ports.in.IReturnQueryHandler;
import org.dxc.changeservice.shared.pagination.dtos.PageResponse;

/**
 * Application boundary for listing attachment metadata within a Change.
 */
public interface IGetChangeAttachmentsHandler
        extends IReturnQueryHandler<PageResponse<AttachmentResponse>, GetChangeAttachmentsQuery> {
}
