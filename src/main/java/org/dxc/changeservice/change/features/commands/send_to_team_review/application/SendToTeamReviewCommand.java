package org.dxc.changeservice.change.features.commands.send_to_team_review.application;

import java.util.UUID;

/**
 * Command payload for the send to team review use case.
 *
 * @param changeId change aggregate identifier
 * @param changeLeadId Change Lead identifier
 * @author SAADEN Yassin
 *
 */
public record SendToTeamReviewCommand(
        UUID changeId,
        String changeLeadId
) {
}
