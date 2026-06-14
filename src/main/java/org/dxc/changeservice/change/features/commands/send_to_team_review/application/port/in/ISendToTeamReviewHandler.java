package org.dxc.changeservice.change.features.commands.send_to_team_review.application.port.in;

import org.dxc.changeservice.change.features.commands.send_to_team_review.application.SendToTeamReviewCommand;
import org.dxc.changeservice.seedwork.application.ports.in.IVoidCommandHandler;

/**
 * Application handler for the send to team review use case.
 *
 * @author SAADEN Yassin
 */
public interface ISendToTeamReviewHandler extends IVoidCommandHandler<SendToTeamReviewCommand> {
}
