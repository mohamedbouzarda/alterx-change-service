package org.dxc.changeservice.change.features.commands.submit_to_outsourcing_manager.application.port.in;

import org.dxc.changeservice.change.features.commands.submit_to_outsourcing_manager.application.SubmitToOutsourcingManagerCommand;
import org.dxc.changeservice.seedwork.application.ports.in.IVoidCommandHandler;

/**
 * Application handler for the submit to outsourcing manager use case.
 *
 * @author SAADEN Yassin
 */
public interface ISubmitToOutsourcingManagerHandler extends IVoidCommandHandler<SubmitToOutsourcingManagerCommand> {
}
