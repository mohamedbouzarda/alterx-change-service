package org.dxc.changeservice.change.features.commands.replace_team_lead.application.port.in;

import org.dxc.changeservice.change.features.commands.replace_team_lead.application.ReplaceTeamLeadCommand;
import org.dxc.changeservice.shared.application.ports.in.IVoidCommandHandler;

/**
 * Inbound application port for the replace team lead use case.
 */
public interface IReplaceTeamLeadHandler extends IVoidCommandHandler<ReplaceTeamLeadCommand> {
}
