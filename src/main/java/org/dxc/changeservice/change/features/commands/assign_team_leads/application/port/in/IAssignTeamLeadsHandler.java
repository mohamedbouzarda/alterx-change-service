package org.dxc.changeservice.change.features.commands.assign_team_leads.application.port.in;

import org.dxc.changeservice.change.features.commands.assign_team_leads.application.AssignTeamLeadsCommand;
import org.dxc.changeservice.shared.application.ports.in.IVoidCommandHandler;

/**
 * Inbound port for the bulk assign team leads use case.
 */
public interface IAssignTeamLeadsHandler extends IVoidCommandHandler<AssignTeamLeadsCommand> {
}
