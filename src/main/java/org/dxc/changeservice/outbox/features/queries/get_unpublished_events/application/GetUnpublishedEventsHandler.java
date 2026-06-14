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
     * Creates a GetUnpublishedEventsHandler instance.
     *
     * @param findUnpublishedEvents find unpublished events value
     */

    public GetUnpublishedEventsHandler(IFindUnpublishedEvents findUnpublishedEvents) {
        this.findUnpublishedEvents = findUnpublishedEvents;
    }
    /**
     * Handles the use-case request.
     *
     * @param query query value
     * @return handler result
     */

    @Override
    public List<OutboxEvent> handle(GetUnpublishedEventsQuery query) {
        return findUnpublishedEvents.findUnpublished(query.limit());
    }
}
