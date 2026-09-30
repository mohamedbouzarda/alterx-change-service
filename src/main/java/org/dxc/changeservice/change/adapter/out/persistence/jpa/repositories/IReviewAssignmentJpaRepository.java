package org.dxc.changeservice.change.adapter.out.persistence.jpa.repositories;

import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.ReviewAssignmentJpaEntity;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.projections.ReviewAssignmentSummaryProjection;
import org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.projections.PendingAssignmentsProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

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
                ra.teamLeadId                AS teamLeadId,
                ra.assignedAt                AS assignedAt,
                ra.reviewDecision            AS reviewDecision,
                ra.reviewedAt                AS reviewedAt,
                ra.justification             AS justification
            FROM ReviewAssignmentJpaEntity ra
            WHERE ra.id IN :ids
            """)
    List<ReviewAssignmentSummaryProjection> findSummariesByIds(@Param("ids") List<UUID> ids);

    @Query("""
            SELECT CASE WHEN COUNT(ra) > 0 THEN true ELSE false END
            FROM ReviewAssignmentJpaEntity ra
            WHERE ra.action.change.id = :changeId
              AND ra.teamLeadId = :teamLeadId
              AND NOT EXISTS (
                  SELECT successor.id
                  FROM ReviewAssignmentJpaEntity successor
                  WHERE successor.previousAssignmentId = ra.id
              )
            """)
    boolean existsCurrentByChangeIdAndTeamLeadId(
            @Param("changeId") UUID changeId,
            @Param("teamLeadId") String teamLeadId
    );

    @Query("""
            SELECT
                COUNT(DISTINCT ra.action.change.id) AS changesWithPending,
                COUNT(ra.id)                        AS pendingAssignments
            FROM ReviewAssignmentJpaEntity ra
            WHERE ra.action.change.changeLeadId = :changeLeadId
              AND ra.action.change.isDeleted = false
              AND ra.action.change.status <> org.dxc.changeservice.change.domain.enums.ChangeStatus.CANCELLED
              AND ra.action.isDeleted = false
              AND ra.isDeleted = false
              AND ra.reviewDecision IS NULL
              AND NOT EXISTS (
                  SELECT successor.id
                  FROM ReviewAssignmentJpaEntity successor
                  WHERE successor.previousAssignmentId = ra.id
              )
            """)
    PendingAssignmentsProjection countPendingAssignments(@Param("changeLeadId") String changeLeadId);
}
