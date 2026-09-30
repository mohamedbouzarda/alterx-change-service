package org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.dtos;

import java.time.Instant;

/**
 * Lean summary of a recently active Change for the dashboard UI.
 *
 * @param key human-readable change key
 * @param title change title
 * @param status change status enum name
 * @param riskLevel risk level enum name
 * @param riskScore numeric risk score
 * @param createdAt creation timestamp
 * @param lastActivityAt last modification timestamp (creation timestamp when never modified)
 * @param actionCount number of active actions
 * @param attachmentCount number of active attachments
 */
public record RecentChangeResponse(
        String key,
        String title,
        String status,
        String riskLevel,
        int riskScore,
        Instant createdAt,
        Instant lastActivityAt,
        long actionCount,
        long attachmentCount
) {
}
