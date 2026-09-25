package org.dxc.changeservice.change.features.queries.filter_deleted_changes.application;

import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;
import org.dxc.changeservice.change.domain.enums.RiskLevel;

import java.time.Instant;

/**
 * Optional criteria for the owning Change Lead's soft-deleted Changes.
 *
 * <p>All fields are nullable. The caller identity is deliberately not part of
 * this object: it is trusted server context supplied by the query, never a
 * browser filter.</p>
 */
public record DeletedChangeFilter(
        ChangeStatus status,
        RiskLevel riskLevel,
        Integer riskScoreMin,
        Integer riskScoreMax,
        Probability probability,
        ImpactLevel impactLevel,
        String clientCampusId,
        String ownerCampusId,
        String keyContains,
        String titleContains,
        String descriptionContains,
        Instant createdAfter,
        Instant createdBefore,
        Instant deletedAfter,
        Instant deletedBefore
) {
}
