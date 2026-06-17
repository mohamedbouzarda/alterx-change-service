package org.dxc.changeservice.change.features.commands.hard_delete_expired_changes.application;

import org.dxc.changeservice.change.features.commands.hard_delete_expired_changes.application.port.in.IHardDeleteExpiredChangesHandler;
import org.dxc.changeservice.change.features.commands.hard_delete_expired_changes.application.port.out.IHardDeleteExpiredChanges;

/**
 * Application handler for the hard delete expired changes use case.
 *
 * @author SAADEN Yassin
 */
public class HardDeleteExpiredChangesHandler
        implements IHardDeleteExpiredChangesHandler {

    private final IHardDeleteExpiredChanges hardDeleteExpiredChanges;
    /**
     * Initializes HardDeleteExpiredChangesHandler with its required collaborators.
     *
     * @param hardDeleteExpiredChanges hard delete expired changes
     */

    public HardDeleteExpiredChangesHandler(IHardDeleteExpiredChanges hardDeleteExpiredChanges) {
        this.hardDeleteExpiredChanges = hardDeleteExpiredChanges;
    }
    /**
     * Executes the application request.
     *
     * @param command command to handle
     */

    @Override
    public void handle(HardDeleteExpiredChangesCommand command) {
        hardDeleteExpiredChanges.hardDelete(command.retentionDays());
    }
}
