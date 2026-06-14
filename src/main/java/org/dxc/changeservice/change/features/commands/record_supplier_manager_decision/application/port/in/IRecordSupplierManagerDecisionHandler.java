package org.dxc.changeservice.change.features.commands.record_supplier_manager_decision.application.port.in;

import org.dxc.changeservice.change.features.commands.record_supplier_manager_decision.application.RecordSupplierManagerDecisionCommand;
import org.dxc.changeservice.seedwork.application.ports.in.IVoidCommandHandler;

/**
 * Application handler for the record supplier manager decision use case.
 *
 * @author SAADEN Yassin
 */
public interface IRecordSupplierManagerDecisionHandler extends IVoidCommandHandler<RecordSupplierManagerDecisionCommand> {
}
