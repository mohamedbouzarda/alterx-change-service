package org.dxc.changeservice.change.features.commands.replace_team_leads.application.port.in;

import org.dxc.changeservice.change.features.commands.replace_team_leads.application.ReplaceTeamLeadsCommand;
import org.dxc.changeservice.shared.application.ports.in.IVoidCommandHandler;

/**
 * Inbound application port for the bulk replace team leads use case.
 */
public interface IReplaceTeamLeadsHandler extends IVoidCommandHandler<ReplaceTeamLeadsCommand> {
}
