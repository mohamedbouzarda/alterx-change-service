package org.dxc.changeservice.outbox.features.queries.get_unpublished_events.application.port.in;

import org.dxc.changeservice.outbox.domain.entities.OutboxEvent;
import org.dxc.changeservice.outbox.features.queries.get_unpublished_events.application.GetUnpublishedEventsQuery;
import org.dxc.changeservice.seedwork.application.ports.in.IQueryHandler;

import java.util.List;

/**
 * Application handler for the get unpublished events use case.
 *
 * @author SAADEN Yassin
 */
public interface IGetUnpublishedEventsHandler extends IQueryHandler<List<OutboxEvent>, GetUnpublishedEventsQuery> {
}
