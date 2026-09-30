package org.dxc.changeservice.change.adapter.out.persistence.jpa.repositories;

import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.ActionJpaEntity;
import org.dxc.changeservice.change.features.queries.get_action_by_id.application.projections.ActionDetailProjection;
import org.dxc.changeservice.change.features.queries.filter_actions.application.projections.ActionSummaryProjection;
import org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.projections.ActionStatusCountProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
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
            SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END
            FROM ActionJpaEntity a
            WHERE a.id = :actionId
              AND a.change.id = :changeId
            """)
    boolean existsByIdAndChangeId(
            @Param("actionId") UUID actionId,
            @Param("changeId") UUID changeId
    );

    @Query("""
            SELECT
                a.id                                        AS id,
                a.actionKey                                 AS key,
                a.title                                     AS title,
                a.description                               AS description,
                a.rollbackPlan                              AS rollbackPlan,
                a.status                                    AS status,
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
            WHERE a.id = :actionId
              AND a.change.id = :changeId
              AND a.isDeleted = false
              AND a.change.isDeleted = false
            """)
    Optional<ActionDetailProjection> findDetailByIdAndChangeId(
            @Param("changeId") UUID changeId,
            @Param("actionId") UUID actionId
    );

    @Query("""
            SELECT
                a.id                                        AS id,
                a.actionKey                                 AS key,
                a.title                                     AS title,
                a.status                                    AS status,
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

    Optional<ActionJpaEntity> findByActionKey(String actionKey);

    @Query("""
            SELECT a.status AS status, COUNT(a) AS count
            FROM ActionJpaEntity a
            WHERE a.change.changeLeadId = :changeLeadId
              AND a.isDeleted = false
              AND a.change.isDeleted = false
              AND a.change.status <> org.dxc.changeservice.change.domain.enums.ChangeStatus.CANCELLED
            GROUP BY a.status
            """)
    List<ActionStatusCountProjection> countActionsByStatus(@Param("changeLeadId") String changeLeadId);
}
