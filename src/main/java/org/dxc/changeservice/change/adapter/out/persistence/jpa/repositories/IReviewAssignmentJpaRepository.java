package org.dxc.changeservice.change.adapter.out.persistence.jpa.repositories;

import org.dxc.changeservice.change.features.queries.filter_pending_team_lead_decisions.application.projections.PendingTeamLeadDecisionProjection;
import org.dxc.changeservice.change.features.queries.filter_my_assigned_actions.application.projections.MyAssignedActionProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

    @Query(value = """
            SELECT
                ra.id          AS assignmentId,
                ra.assignedAt  AS assignedAt,
                c.id           AS changeId,
                c.changeKey    AS changeKey,
                c.title        AS changeTitle,
                a.id           AS actionId,
                a.actionKey    AS actionKey,
                a.title        AS actionTitle
            FROM ReviewAssignmentJpaEntity ra
            JOIN ra.action a
            JOIN a.change c
            WHERE ra.teamLeadId = :teamLeadId
              AND ra.reviewDecision IS NULL
              AND ra.isDeleted = false
              AND a.isDeleted = false
              AND c.isDeleted = false
              AND a.status = org.dxc.changeservice.change.domain.enums.ActionStatus.IN_REVIEW
              AND c.status = org.dxc.changeservice.change.domain.enums.ChangeStatus.TEAM_REVIEW
              AND NOT EXISTS (
                  SELECT successor.id
                  FROM ReviewAssignmentJpaEntity successor
                  WHERE successor.previousAssignmentId = ra.id
              )
            ORDER BY ra.assignedAt ASC
            """,
            countQuery = """
            SELECT COUNT(ra)
            FROM ReviewAssignmentJpaEntity ra
            JOIN ra.action a
            JOIN a.change c
            WHERE ra.teamLeadId = :teamLeadId
              AND ra.reviewDecision IS NULL
              AND ra.isDeleted = false
              AND a.isDeleted = false
              AND c.isDeleted = false
              AND a.status = org.dxc.changeservice.change.domain.enums.ActionStatus.IN_REVIEW
              AND c.status = org.dxc.changeservice.change.domain.enums.ChangeStatus.TEAM_REVIEW
              AND NOT EXISTS (
                  SELECT successor.id
                  FROM ReviewAssignmentJpaEntity successor
                  WHERE successor.previousAssignmentId = ra.id
              )
            """)
    Page<PendingTeamLeadDecisionProjection> findPendingDecisions(
            @Param("teamLeadId") String teamLeadId,
            Pageable pageable
    );

    /**
     * Finds the Actions the Team Lead approved and therefore executes: approved, non-superseded
     * assignments whose Action is ready for, in, or past execution. Actions in progress come first.
     */
    @Query(value = """
            SELECT
                ra.id          AS assignmentId,
                ra.assignedAt  AS assignedAt,
                c.id           AS changeId,
                c.changeKey    AS changeKey,
                c.title        AS changeTitle,
                c.status       AS changeStatus,
                c.riskLevel    AS riskLevel,
                a.id           AS actionId,
                a.actionKey    AS actionKey,
                a.title        AS actionTitle,
                a.status       AS actionStatus
            FROM ReviewAssignmentJpaEntity ra
            JOIN ra.action a
            JOIN a.change c
            WHERE ra.teamLeadId = :teamLeadId
              AND ra.reviewDecision = org.dxc.changeservice.change.domain.enums.ReviewDecision.APPROVED
              AND ra.isDeleted = false
              AND a.isDeleted = false
              AND c.isDeleted = false
              AND a.status IN (
                  org.dxc.changeservice.change.domain.enums.ActionStatus.READY_FOR_EXECUTION,
                  org.dxc.changeservice.change.domain.enums.ActionStatus.IN_PROGRESS,
                  org.dxc.changeservice.change.domain.enums.ActionStatus.DONE
              )
              AND NOT EXISTS (
                  SELECT successor.id
                  FROM ReviewAssignmentJpaEntity successor
                  WHERE successor.previousAssignmentId = ra.id
              )
            ORDER BY CASE a.status
                         WHEN org.dxc.changeservice.change.domain.enums.ActionStatus.IN_PROGRESS THEN 0
                         WHEN org.dxc.changeservice.change.domain.enums.ActionStatus.READY_FOR_EXECUTION THEN 1
                         ELSE 2
                     END ASC,
                     ra.assignedAt ASC
            """,
            countQuery = """
            SELECT COUNT(ra)
            FROM ReviewAssignmentJpaEntity ra
            JOIN ra.action a
            JOIN a.change c
            WHERE ra.teamLeadId = :teamLeadId
              AND ra.reviewDecision = org.dxc.changeservice.change.domain.enums.ReviewDecision.APPROVED
              AND ra.isDeleted = false
              AND a.isDeleted = false
              AND c.isDeleted = false
              AND a.status IN (
                  org.dxc.changeservice.change.domain.enums.ActionStatus.READY_FOR_EXECUTION,
                  org.dxc.changeservice.change.domain.enums.ActionStatus.IN_PROGRESS,
                  org.dxc.changeservice.change.domain.enums.ActionStatus.DONE
              )
              AND NOT EXISTS (
                  SELECT successor.id
                  FROM ReviewAssignmentJpaEntity successor
                  WHERE successor.previousAssignmentId = ra.id
              )
            """)
    Page<MyAssignedActionProjection> findAssignedActions(
            @Param("teamLeadId") String teamLeadId,
            Pageable pageable
    );
}
