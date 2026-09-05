package org.dxc.changeservice.change.features.commands.unassign_team_leads.application.port.in;

import org.dxc.changeservice.change.features.commands.unassign_team_leads.application.UnassignTeamLeadsCommand;
import org.dxc.changeservice.shared.application.ports.in.IVoidCommandHandler;

/**
 * Inbound port for the unassign team leads use case.
 */
public interface IUnassignTeamLeadsHandler extends IVoidCommandHandler<UnassignTeamLeadsCommand> {
}
