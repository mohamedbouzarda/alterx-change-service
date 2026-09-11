package org.dxc.changeservice.change.features.queries.get_attachment_by_id.application.port.in;

import org.dxc.changeservice.change.features.queries.get_attachment_by_id.application.GetAttachmentByIdQuery;
import org.dxc.changeservice.shared.application.ports.in.IReturnQueryHandler;

/**
 * Application input boundary for generating an attachment's signed download URL.
 */
public interface IGetAttachmentByIdHandler
        extends IReturnQueryHandler<String, GetAttachmentByIdQuery> {
}
