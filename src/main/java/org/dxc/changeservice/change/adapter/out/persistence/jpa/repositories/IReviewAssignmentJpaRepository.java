package org.dxc.changeservice.change.adapter.out.persistence.jpa.repositories;

import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.ReviewAssignmentJpaEntity;
import org.dxc.changeservice.change.features.queries.common.projections.ReviewAssignmentSummaryProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

/**
 * Contract for review assignment jpa repository.
 */
public interface IReviewAssignmentJpaRepository
        extends JpaRepository<ReviewAssignmentJpaEntity, UUID>,
        QuerydslPredicateExecutor<ReviewAssignmentJpaEntity> {

    @Query("""
            SELECT
                ra.id                        AS id,
                ra.previousAssignmentId      AS previousAssignmentId,
                CASE WHEN EXISTS (
                    SELECT successor.id FROM ReviewAssignmentJpaEntity successor
                    WHERE successor.previousAssignmentId = ra.id
                ) THEN false ELSE true END   AS active,
                ra.action.id                 AS actionId,
                ra.action.title              AS actionTitle,
                ra.action.change.id          AS changeId,
                ra.action.change.changeKey   AS changeKey,
                ra.teamLeadId                AS teamLeadId,
                ra.assignedAt                AS assignedAt,
                ra.reviewDecision            AS reviewDecision,
                ra.reviewedAt                AS reviewedAt,
                ra.justification             AS justification
            FROM ReviewAssignmentJpaEntity ra
            WHERE ra.id IN :ids
            """)
    List<ReviewAssignmentSummaryProjection> findSummariesByIds(@Param("ids") List<UUID> ids);
}
