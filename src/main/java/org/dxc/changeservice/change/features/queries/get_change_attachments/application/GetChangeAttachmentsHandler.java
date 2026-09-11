package org.dxc.changeservice.change.features.queries.get_change_attachments.application;

import org.dxc.changeservice.change.features.queries.get_change_attachments.application.dtos.AttachmentResponse;
import org.dxc.changeservice.change.features.queries.get_change_attachments.application.mappers.AttachmentProjectionToDto;
import org.dxc.changeservice.change.features.queries.shared.application.ports.out.IChangeExistence;
import org.dxc.changeservice.change.features.queries.get_change_attachments.application.port.in.IGetChangeAttachmentsHandler;
import org.dxc.changeservice.change.features.queries.get_change_attachments.application.port.out.IGetChangeAttachments;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.shared.pagination.dtos.PageResponse;

/**
 * Lists attachment metadata after verifying that the parent Change exists.
 */
public class GetChangeAttachmentsHandler implements IGetChangeAttachmentsHandler {

    private final IChangeExistence changeExistence;
    private final IGetChangeAttachments getChangeAttachments;

    public GetChangeAttachmentsHandler(
            IChangeExistence changeExistence,
            IGetChangeAttachments getChangeAttachments
    ) {
        this.changeExistence = changeExistence;
        this.getChangeAttachments = getChangeAttachments;
    }

    @Override
    public PageResponse<AttachmentResponse> handle(GetChangeAttachmentsQuery query) {
        if (!changeExistence.existsById(query.changeId())) {
            throw new ResourceNotFoundException("Change", query.changeId());
        }

        return PageResponse.from(
                getChangeAttachments.findByChangeId(query.changeId(), query.pageRequest())
                        .map(AttachmentProjectionToDto::toResponse)
        );
    }
}
