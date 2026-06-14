package org.dxc.changeservice.change.features.commands.notify_assigned_team_leads.application.port.in;

import org.dxc.changeservice.change.features.commands.notify_assigned_team_leads.application.NotifyAssignedTeamLeadsCommand;
import org.dxc.changeservice.seedwork.application.ports.in.IVoidCommandHandler;

/**
 * Application handler for the notify assigned team leads use case.
 *
 * @author SAADEN Yassin
 */
public interface INotifyAssignedTeamLeadsHandler extends IVoidCommandHandler<NotifyAssignedTeamLeadsCommand> {
}
