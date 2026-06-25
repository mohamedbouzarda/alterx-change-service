package org.dxc.changeservice.change.features.commands.record_outsourcing_manager_decision.application.port.in;

import org.dxc.changeservice.change.features.commands.record_outsourcing_manager_decision.application.RecordOutsourcingManagerDecisionCommand;
import org.dxc.changeservice.seedwork.application.ports.in.IVoidCommandHandler;

/**
 * Application handler for the record outsourcing manager decision use case.
 *
 * @author SAADEN Yassin
 */
public interface IRecordOutsourcingManagerDecisionHandler extends IVoidCommandHandler<RecordOutsourcingManagerDecisionCommand> {
}
