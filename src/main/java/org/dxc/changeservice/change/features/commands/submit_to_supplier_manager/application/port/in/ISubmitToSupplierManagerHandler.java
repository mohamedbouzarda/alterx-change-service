package org.dxc.changeservice.change.features.commands.submit_to_supplier_manager.application.port.in;

import org.dxc.changeservice.change.features.commands.submit_to_supplier_manager.application.SubmitToSupplierManagerCommand;
import org.dxc.changeservice.seedwork.application.ports.in.IVoidCommandHandler;

/**
 * Application handler for the submit to supplier manager use case.
 *
 * @author SAADEN Yassin
 */
public interface ISubmitToSupplierManagerHandler extends IVoidCommandHandler<SubmitToSupplierManagerCommand> {
}
