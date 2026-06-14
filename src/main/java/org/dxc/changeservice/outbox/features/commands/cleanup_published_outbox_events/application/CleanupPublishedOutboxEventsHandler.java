package org.dxc.changeservice.outbox.features.commands.cleanup_published_outbox_events.application;

import org.dxc.changeservice.outbox.features.commands.cleanup_published_outbox_events.application.port.in.ICleanupPublishedOutboxEventsHandler;
import org.dxc.changeservice.outbox.features.commands.cleanup_published_outbox_events.application.port.out.ICleanupPublishedOutboxEvents;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Application handler for the cleanup published outbox events use case.
 *
 * @author SAADEN Yassin
 */
public class CleanupPublishedOutboxEventsHandler implements ICleanupPublishedOutboxEventsHandler {

    ICleanupPublishedOutboxEvents cleanupPublishedOutboxEvents;
    /**
     * Creates a CleanupPublishedOutboxEventsHandler instance.
     *
     * @param cleanupPublishedOutboxEvents cleanup published outbox events value
     */

    public CleanupPublishedOutboxEventsHandler(ICleanupPublishedOutboxEvents cleanupPublishedOutboxEvents) {
        this.cleanupPublishedOutboxEvents = cleanupPublishedOutboxEvents;
    }
    /**
     * Handles the use-case request.
     *
     * @param command command to handle
     */

    @Override
    public void handle(CleanupPublishedOutboxEventsCommand command) {
        int retentionDays = command.retentionDays();
        Instant cutoff = Instant.now().minus(retentionDays, ChronoUnit.DAYS);
        cleanupPublishedOutboxEvents.cleanupPublishedOutboxEvents(cutoff);
    }
}
