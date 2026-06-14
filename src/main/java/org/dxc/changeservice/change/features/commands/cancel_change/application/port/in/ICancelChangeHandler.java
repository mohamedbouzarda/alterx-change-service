package org.dxc.changeservice.change.features.commands.cancel_change.application.port.in;

import org.dxc.changeservice.change.features.commands.cancel_change.application.CancelChangeCommand;
import org.dxc.changeservice.seedwork.application.ports.in.IVoidCommandHandler;

/**
 * Application handler for the cancel change use case.
 *
 * @author SAADEN Yassin
 */
public interface ICancelChangeHandler extends IVoidCommandHandler<CancelChangeCommand> {
}
