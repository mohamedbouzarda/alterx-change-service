package org.dxc.changeservice.outbox.features.queries.get_unpublished_events.application;

/**
 * Query payload for the get unpublished events use case.
 *
 * @author SAADEN Yassin
 */
public record GetUnpublishedEventsQuery(
        int limit
) {
}
