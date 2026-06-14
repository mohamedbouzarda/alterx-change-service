package org.dxc.changeservice.change.features.commands.hard_delete_expired_changes.application.port.in;

import org.dxc.changeservice.change.features.commands.hard_delete_expired_changes.application.HardDeleteExpiredChangesCommand;
import org.dxc.changeservice.seedwork.application.ports.in.IVoidCommandHandler;

/**
 * Application handler for the hard delete expired changes use case.
 *
 * @author SAADEN Yassin
 */
public interface IHardDeleteExpiredChangesHandler extends IVoidCommandHandler<HardDeleteExpiredChangesCommand> {
}
