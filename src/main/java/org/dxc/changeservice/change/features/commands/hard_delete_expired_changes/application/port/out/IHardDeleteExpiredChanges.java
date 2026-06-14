package org.dxc.changeservice.change.features.commands.hard_delete_expired_changes.application.port.out;

/**
 * Feature port for the hard delete expired changes use case.
 *
 * @author SAADEN Yassin
 */
public interface IHardDeleteExpiredChanges {
    int hardDelete(int retentionDays);
}
