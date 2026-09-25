package org.dxc.changeservice.change.features.commands.restore_changes.application.port.in;

import org.dxc.changeservice.change.features.commands.restore_changes.application.RestoreChangesCommand;
import org.dxc.changeservice.shared.application.ports.in.IReturnCommandHandler;

import java.util.List;
import java.util.UUID;

/**
 * Inbound application port for restoring multiple soft-deleted changes.
 */
public interface IRestoreChangesHandler extends IReturnCommandHandler<List<UUID>, RestoreChangesCommand> {
}
