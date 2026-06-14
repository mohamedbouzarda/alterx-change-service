package org.dxc.changeservice.change.features.commands.assign_team_lead.application.port.in;

import org.dxc.changeservice.change.features.commands.assign_team_lead.application.AssignTeamLeadCommand;
import org.dxc.changeservice.seedwork.application.ports.in.IVoidCommandHandler;

/**
 * Application handler for the assign team lead use case.
 *
 * @author SAADEN Yassin
 */
public interface IAssignTeamLeadHandler extends IVoidCommandHandler<AssignTeamLeadCommand> {
}
