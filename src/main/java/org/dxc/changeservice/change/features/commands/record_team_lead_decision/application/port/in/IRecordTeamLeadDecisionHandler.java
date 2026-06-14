package org.dxc.changeservice.change.features.commands.record_team_lead_decision.application.port.in;

import org.dxc.changeservice.change.features.commands.record_team_lead_decision.application.RecordTeamLeadDecisionCommand;
import org.dxc.changeservice.seedwork.application.ports.in.IVoidCommandHandler;

/**
 * Application handler for the record team lead decision use case.
 *
 * @author SAADEN Yassin
 */
public interface IRecordTeamLeadDecisionHandler extends IVoidCommandHandler<RecordTeamLeadDecisionCommand> {
}
