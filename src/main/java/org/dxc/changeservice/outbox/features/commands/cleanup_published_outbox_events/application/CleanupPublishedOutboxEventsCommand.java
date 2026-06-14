package org.dxc.changeservice.outbox.features.commands.cleanup_published_outbox_events.application;

/**
 * Command payload for the cleanup published outbox events use case.
 *
 * @author SAADEN Yassin
 */
public record CleanupPublishedOutboxEventsCommand(
        int retentionDays
) {
}
