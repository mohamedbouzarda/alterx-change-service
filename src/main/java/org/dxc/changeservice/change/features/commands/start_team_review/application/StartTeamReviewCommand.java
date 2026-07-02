package org.dxc.changeservice.change.features.commands.start_team_review.application;

import java.util.UUID;

/**
 * Command payload for the start team review use case.
 *
 * @param changeId change aggregate identifier
 * @param changeLeadId Change Lead identifier
 * @author SAADEN Yassin
 *
 */
public record StartTeamReviewCommand(
        UUID changeId,
        String changeLeadId
) {
}
