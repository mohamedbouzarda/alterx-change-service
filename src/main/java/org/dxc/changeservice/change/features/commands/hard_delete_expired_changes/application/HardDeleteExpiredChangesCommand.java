package org.dxc.changeservice.change.features.commands.hard_delete_expired_changes.application;

/**
 * Command payload for the hard delete expired changes use case.
 *
 * @param retentionDays retention period in days
 * @author SAADEN Yassin
 *
 */
public record HardDeleteExpiredChangesCommand(
        int retentionDays
) {
}
