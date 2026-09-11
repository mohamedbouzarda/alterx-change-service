package org.dxc.changeservice.change.features.commands.unassign_team_lead.application.port.in;

import org.dxc.changeservice.change.features.commands.unassign_team_lead.application.UnassignTeamLeadCommand;
import org.dxc.changeservice.shared.application.ports.in.IVoidCommandHandler;

/**
 * Inbound port for the unassign team lead use case.
 */
public interface IUnassignTeamLeadHandler extends IVoidCommandHandler<UnassignTeamLeadCommand> {
}
