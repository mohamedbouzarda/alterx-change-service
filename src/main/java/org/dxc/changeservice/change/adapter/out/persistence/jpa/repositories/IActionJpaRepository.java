package org.dxc.changeservice.change.adapter.out.persistence.jpa.repositories;

import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.ActionJpaEntity;
import org.dxc.changeservice.change.features.queries.common.projections.ActionSummaryProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

/**
 * Read-only repository for direct Action queries.
 * Used ONLY by query handlers — never by command handlers.
 * Command handlers always go through Change → changeRepository.findById().
 */
public interface IActionJpaRepository
        extends JpaRepository<ActionJpaEntity, UUID>,
        QuerydslPredicateExecutor<ActionJpaEntity> {

    @Query("""
            SELECT
                a.id                                        AS id,
                a.title                                     AS title,
                a.status                                    AS status,
                a.change.id                                 AS changeId,
                a.change.changeKey                          AS changeKey,
                a.change.title                              AS changeTitle,
                a.createdAt                                 AS createdAt,
                (SELECT COUNT(ra) FROM ReviewAssignmentJpaEntity ra
                 WHERE ra.action = a)                       AS assignmentCount,
                (SELECT COUNT(ra) FROM ReviewAssignmentJpaEntity ra
                 WHERE ra.action = a
                   AND ra.reviewDecision IS NULL
                   AND NOT EXISTS (SELECT successor.id FROM ReviewAssignmentJpaEntity successor
                                   WHERE successor.previousAssignmentId = ra.id)) AS pendingAssignmentCount,
                (SELECT COUNT(ra) FROM ReviewAssignmentJpaEntity ra
                 WHERE ra.action = a
                   AND ra.reviewDecision = org.dxc.changeservice.change.domain.enums.ReviewDecision.APPROVED
                   AND NOT EXISTS (SELECT successor.id FROM ReviewAssignmentJpaEntity successor
                                   WHERE successor.previousAssignmentId = ra.id)) AS approvedCount,
                (SELECT COUNT(ra) FROM ReviewAssignmentJpaEntity ra
                 WHERE ra.action = a
                   AND ra.reviewDecision = org.dxc.changeservice.change.domain.enums.ReviewDecision.REQUEST_REWORK
                   AND NOT EXISTS (SELECT successor.id FROM ReviewAssignmentJpaEntity successor
                                   WHERE successor.previousAssignmentId = ra.id)) AS reworkRequestedCount,
                (SELECT COUNT(ra) FROM ReviewAssignmentJpaEntity ra
                 WHERE ra.action = a
                   AND ra.reviewDecision = org.dxc.changeservice.change.domain.enums.ReviewDecision.REJECTED
                   AND NOT EXISTS (SELECT successor.id FROM ReviewAssignmentJpaEntity successor
                                   WHERE successor.previousAssignmentId = ra.id)) AS replacementRequiredCount
            FROM ActionJpaEntity a
            WHERE a.id IN :ids
            """)
    List<ActionSummaryProjection> findSummariesByIds(@Param("ids") List<UUID> ids);
}
