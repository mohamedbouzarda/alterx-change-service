package org.dxc.changeservice.outbox.features.queries.get_unpublished_events.application.port.in;

import org.dxc.changeservice.outbox.domain.entities.OutboxEvent;
import org.dxc.changeservice.outbox.features.queries.get_unpublished_events.application.GetUnpublishedEventsQuery;
import org.dxc.changeservice.seedwork.application.ports.in.IReturnQueryHandler;

import java.util.List;

/**
 * Application handler for the get unpublished events use case.
 *
 */
public interface IGetUnpublishedEventsHandler extends IReturnQueryHandler<List<OutboxEvent>, GetUnpublishedEventsQuery> {
}
