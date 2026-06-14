package org.dxc.changeservice.change.features.commands.mark_change_as_scheduled.application.port.in;

import org.dxc.changeservice.change.features.commands.mark_change_as_scheduled.application.MarkChangeAsScheduledCommand;
import org.dxc.changeservice.seedwork.application.ports.in.IVoidCommandHandler;

/**
 * Application handler for the mark change as scheduled use case.
 *
 * @author SAADEN Yassin
 */
public interface IMarkChangeAsScheduledHandler extends IVoidCommandHandler<MarkChangeAsScheduledCommand> {
}
