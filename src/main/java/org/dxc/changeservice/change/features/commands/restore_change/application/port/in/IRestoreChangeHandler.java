package org.dxc.changeservice.change.features.commands.restore_change.application.port.in;

import org.dxc.changeservice.change.features.commands.restore_change.application.RestoreChangeCommand;
import org.dxc.changeservice.seedwork.application.ports.in.IReturnCommandHandler;

import java.util.UUID;

/**
 * Application handler for the restore change use case.
 *
 * @author SAADEN Yassin
 */
public interface IRestoreChangeHandler extends IReturnCommandHandler<UUID, RestoreChangeCommand> {
}
