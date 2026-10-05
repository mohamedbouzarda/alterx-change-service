package org.dxc.changeservice.change.features.queries.filter_pending_team_lead_decisions.application.dtos;

import java.time.Instant;
import java.util.UUID;

/**
 * One review assignment still awaiting the calling Team Lead decision.
 *
 * @param assignmentId pending review assignment identifier
 * @param assignedAt assignment creation timestamp
 * @param changeId Change identifier
 * @param changeKey human-readable Change key
 * @param changeTitle Change title
 * @param actionId Action identifier
 * @param actionKey human-readable Action key
 * @param actionTitle Action title
 */
public record PendingTeamLeadDecisionResponse(
        UUID assignmentId,
        Instant assignedAt,
        UUID changeId,
        String changeKey,
        String changeTitle,
        UUID actionId,
        String actionKey,
        String actionTitle
) {
}
