package org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.dtos;

/**
 * Distribution entry for Change risk level.
 *
 * @param riskLevel risk level enum name
 * @param count total count of changes with this risk level
 */
public record ChangeRiskLevelCountResponse(
        String riskLevel,
        long count
) {
}
