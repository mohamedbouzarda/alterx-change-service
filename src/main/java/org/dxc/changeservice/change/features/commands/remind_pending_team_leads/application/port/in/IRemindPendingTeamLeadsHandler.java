package org.dxc.changeservice.change.features.commands.remind_pending_team_leads.application.port.in;

import org.dxc.changeservice.change.features.commands.remind_pending_team_leads.application.RemindPendingTeamLeadsCommand;
import org.dxc.changeservice.seedwork.application.ports.in.IVoidCommandHandler;

/**
 * Application port for reminding pending Team Leads on one Change.
 *
 * @author SAADEN Yassin
 */
public interface IRemindPendingTeamLeadsHandler extends IVoidCommandHandler<RemindPendingTeamLeadsCommand> {
}
