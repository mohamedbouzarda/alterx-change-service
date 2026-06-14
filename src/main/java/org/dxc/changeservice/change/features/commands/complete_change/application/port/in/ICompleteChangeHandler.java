package org.dxc.changeservice.change.features.commands.complete_change.application.port.in;

import org.dxc.changeservice.change.features.commands.complete_change.application.CompleteChangeCommand;
import org.dxc.changeservice.seedwork.application.ports.in.IVoidCommandHandler;

/**
 * Application handler for the complete change use case.
 *
 * @author SAADEN Yassin
 */
public interface ICompleteChangeHandler extends IVoidCommandHandler<CompleteChangeCommand> {
}