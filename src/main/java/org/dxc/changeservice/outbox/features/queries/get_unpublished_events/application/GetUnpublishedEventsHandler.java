package org.dxc.changeservice.outbox.features.queries.get_unpublished_events.application;

import org.dxc.changeservice.outbox.domain.entities.OutboxEvent;
import org.dxc.changeservice.outbox.features.queries.get_unpublished_events.application.port.in.IGetUnpublishedEventsHandler;
import org.dxc.changeservice.outbox.features.queries.get_unpublished_events.application.port.out.IFindUnpublishedEvents;

import java.util.List;

/**
 * Application handler for the get unpublished events use case.
 *
 * @author SAADEN Yassin
 */
public class GetUnpublishedEventsHandler implements IGetUnpublishedEventsHandler {

    private final IFindUnpublishedEvents findUnpublishedEvents;
    /**
     * Initializes GetUnpublishedEventsHandler with its required collaborators.
     *
     * @param findUnpublishedEvents find unpublished events
     */

    public GetUnpublishedEventsHandler(IFindUnpublishedEvents findUnpublishedEvents) {
        this.findUnpublishedEvents = findUnpublishedEvents;
    }
    /**
     * Executes the application request.
     *
     * @param query query
     * @return handler result
     */

    @Override
    public List<OutboxEvent> handle(GetUnpublishedEventsQuery query) {
        return findUnpublishedEvents.findUnpublished(query.limit());
    }
}
