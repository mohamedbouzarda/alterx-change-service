package org.dxc.changeservice.platform.outbox.features.queries.get_unpublished_events.application.port.in;

import org.dxc.changeservice.platform.outbox.domain.entities.OutboxEvent;
import org.dxc.changeservice.platform.outbox.features.queries.get_unpublished_events.application.GetUnpublishedEventsQuery;
import org.dxc.changeservice.shared.application.ports.in.IReturnQueryHandler;

import java.util.List;

/**
 * Application handler for the get unpublished events use case.
 *
 */
public interface IGetUnpublishedEventsHandler extends IReturnQueryHandler<List<OutboxEvent>, GetUnpublishedEventsQuery> {
}
