package org.dxc.changeservice.outbox.features.commands.cleanup_published_outbox_events.application;

/**
 * Command payload for the cleanup published outbox events use case.
 *
 * @param retentionDays retention period in days
 * @author SAADEN Yassin
 *
 */
public record CleanupPublishedOutboxEventsCommand(
        int retentionDays
) {
}
