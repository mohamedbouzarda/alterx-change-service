package org.dxc.changeservice.change.features.queries.common.dtos;

import java.time.Instant;
import java.util.UUID;

/**
 * Flat response for paginated Action lists.
 * Contains the parent Change key and title so the frontend
 * can show context without a second request.
 *
 * @param id resource identifier
 * @param title title text
 * @param status lifecycle status
 * @param changeId change aggregate identifier
 * @param changeKey change business key
 * @param changeTitle change title
 * @param createdAt creation timestamp
 * @param assignmentCount number of assignments
 * @param pendingAssignmentCount number of pending assignments
 * @author SAADEN Yassin
 */
public record ActionSummaryResponse(
        UUID id,
        String title,
        String status,
        UUID changeId,
        String changeKey,       // e.g. "CHG-202604-0001"
        String changeTitle,     // parent Change title for context
        Instant createdAt,
        long assignmentCount,        // total assignments (all history)
        long pendingAssignmentCount, // currently pending (awaiting decision)
        long approvedCount,
        long reworkRequestedCount,
        long replacementRequiredCount
) {}
