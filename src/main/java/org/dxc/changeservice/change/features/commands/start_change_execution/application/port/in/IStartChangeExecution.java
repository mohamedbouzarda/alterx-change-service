package org.dxc.changeservice.change.features.commands.start_change_execution.application.port.in;

import org.dxc.changeservice.change.features.commands.start_change_execution.application.StartChangeExecutionCommand;
import org.dxc.changeservice.seedwork.application.ports.in.IVoidCommandHandler;

/**
 * Feature port for the start change execution use case.
 *
 * @author SAADEN Yassin
 */
public interface IStartChangeExecution extends IVoidCommandHandler<StartChangeExecutionCommand> {
}
