package org.dxc.changeservice.outbox.features.queries.get_unpublished_events.application.port.out;

import org.dxc.changeservice.outbox.domain.entities.OutboxEvent;

import java.util.List;

/**
 * Feature port for the find unpublished events use case.
 *
 * @author SAADEN Yassin
 */
public interface IFindUnpublishedEvents {
    List<OutboxEvent> findUnpublished(int limit);
}
