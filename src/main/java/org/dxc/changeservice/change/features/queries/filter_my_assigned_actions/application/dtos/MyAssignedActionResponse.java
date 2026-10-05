package org.dxc.changeservice.change.features.queries.filter_my_assigned_actions.application.dtos;

import java.time.Instant;
import java.util.UUID;

/**
 * One Action the calling Team Lead approved and is therefore responsible for executing.
 *
 * @param assignmentId approved review assignment identifier
 * @param assignedAt assignment creation timestamp
 * @param changeId parent Change identifier
 * @param changeKey human-readable Change key
 * @param changeTitle Change title
 * @param changeStatus Change lifecycle status
 * @param riskLevel risk level assessed for the parent Change
 * @param actionId Action identifier
 * @param actionKey human-readable Action key
 * @param actionTitle Action title
 * @param actionStatus Action lifecycle status
 * @param completable whether the Team Lead can mark the Action as done right now
 */
public record MyAssignedActionResponse(
        UUID assignmentId,
        Instant assignedAt,
        UUID changeId,
        String changeKey,
        String changeTitle,
        String changeStatus,
        String riskLevel,
        UUID actionId,
        String actionKey,
        String actionTitle,
        String actionStatus,
        boolean completable
) {
}
