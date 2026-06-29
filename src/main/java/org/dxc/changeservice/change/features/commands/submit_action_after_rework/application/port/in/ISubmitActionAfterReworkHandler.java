package org.dxc.changeservice.change.features.commands.submit_action_after_rework.application.port.in;

import org.dxc.changeservice.change.features.commands.submit_action_after_rework.application.SubmitActionAfterReworkCommand;
import org.dxc.changeservice.seedwork.application.ports.in.IVoidCommandHandler;

/** Application port for submitting an edited Action revision for review. */
public interface ISubmitActionAfterReworkHandler extends IVoidCommandHandler<SubmitActionAfterReworkCommand> {
}
