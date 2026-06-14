package org.dxc.changeservice.change.features.commands.mark_action_as_done.application.port.in;

import org.dxc.changeservice.change.features.commands.mark_action_as_done.application.MarkActionAsDoneCommand;
import org.dxc.changeservice.seedwork.application.ports.in.IVoidCommandHandler;

/**
 * Application handler for the mark action as done use case.
 *
 * @author SAADEN Yassin
 */
public interface IMarkActionAsDoneHandler extends IVoidCommandHandler<MarkActionAsDoneCommand> {
}