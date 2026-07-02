package org.dxc.changeservice.change.features.commands.start_team_review.application.port.in;

import org.dxc.changeservice.change.features.commands.start_team_review.application.StartTeamReviewCommand;
import org.dxc.changeservice.seedwork.application.ports.in.IVoidCommandHandler;

/**
 * Application handler for the start team review use case.
 *
 * @author SAADEN Yassin
 */
public interface IStartTeamReviewHandler extends IVoidCommandHandler<StartTeamReviewCommand> {
}
