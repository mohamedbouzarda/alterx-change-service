package org.dxc.changeservice.change.adapter.out.persistence.jpa.repositories;

import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.ChangeJpaEntity;
import org.dxc.changeservice.change.features.queries.common.projections.ChangeSummaryProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Contract for change jpa repository.
 */
public interface IChangeJpaRepository extends JpaRepository<ChangeJpaEntity, UUID>, QuerydslPredicateExecutor<ChangeJpaEntity> {

    // -------------------------------------------------------------------------
    // Identity lookups — always load the full graph (used by commands)
    // -------------------------------------------------------------------------

    /**
     * WHY @EntityGraph here: findByIdWithFullGraph is used by every command handler
     * (findById → mutate → save). Without it, accessing actions/attachments after load
     * triggers separate queries. The EntityGraph ensures one JOIN query loads everything.
     */
    /**
     * WHY @EntityGraph here: findByKey is used by the detail query handler.
     * Without it, the returned entity has lazy collections that trigger N+1 on access.
     */
    @EntityGraph(attributePaths = {"actions", "actions.reviewAssignments", "attachments"})
    @Query("SELECT c FROM ChangeJpaEntity c WHERE c.id = :id")
    Optional<ChangeJpaEntity> findByIdWithFullGraph(@Param("id") UUID id);

    @Query(value = "SELECT * FROM changes WHERE id = :id AND is_deleted = true", nativeQuery = true)
    Optional<ChangeJpaEntity> findRestorableById(@Param("id") UUID id);

    @EntityGraph(attributePaths = {"actions", "actions.reviewAssignments", "attachments"})
    @Query("SELECT c FROM ChangeJpaEntity c WHERE c.changeKey = :changeKey")
    Optional<ChangeJpaEntity> findByChangeKeyWithFullGraph(@Param("changeKey") String changeKey);

    boolean existsByChangeKey(String changeKey);

    // -------------------------------------------------------------------------
    // Full domain object pages — for the rare cases where full Change is needed
    // -------------------------------------------------------------------------

    Page<ChangeJpaEntity> findByChangeLeadId(String changeLeadId, Pageable pageable);

    @Query("""
            SELECT DISTINCT c FROM ChangeJpaEntity c
            JOIN c.actions a
            JOIN a.reviewAssignments ra
            WHERE ra.teamLeadId = :teamLeadId
              AND NOT EXISTS (
                  SELECT successor.id
                  FROM ReviewAssignmentJpaEntity successor
                  WHERE successor.previousAssignmentId = ra.id
              )
            """)
    Page<ChangeJpaEntity> findByAssignedTeamLeadId(
            @Param("teamLeadId") String teamLeadId, Pageable pageable);

    // -------------------------------------------------------------------------
    // Summary projections — NO lazy loading, counts computed by DB
    //
    // WHY this eliminates N+1:
    // Before: query returns 20 ChangeJpaEntity rows → for each, getActions().size()
    //         triggers SELECT FROM actions WHERE change_id = ? → 20 extra queries.
    // After:  one query with COUNT subqueries → DB returns actionCount and
    //         attachmentCount as plain longs → zero lazy loads.
    // -------------------------------------------------------------------------

    // Given a list of IDs, returns summary projections with DB-computed counts.
    // The WHERE c.id IN :ids keeps this fast — no full scan.
    @Query("""
            SELECT
                c.id                AS id,
                c.changeKey         AS changeKey,
                c.title             AS title,
                c.changeClientCampusId AS changeClientCampusId,
                c.status            AS status,
                c.riskLevel         AS riskLevel,
                c.riskScore         AS riskScore,
                c.changeLeadId      AS changeLeadId,
                c.createdAt         AS createdAt,
                (SELECT COUNT(a) FROM ActionJpaEntity a WHERE a.change = c)           AS actionCount,
                (SELECT COUNT(att) FROM AttachmentJpaEntity att WHERE att.change = c) AS attachmentCount
            FROM ChangeJpaEntity c
            WHERE c.id IN :ids
            """)
    List<ChangeSummaryProjection> findSummariesByIds(@Param("ids") List<UUID> ids);

    // -------------------------------------------------------------------------
    // Scheduler — expired assignments (already efficient, uses flat projection)
    // -------------------------------------------------------------------------

    @Query("""
            SELECT c.id, a.id, ra.teamLeadId
            FROM ChangeJpaEntity c
            JOIN c.actions a
            JOIN a.reviewAssignments ra
            WHERE ra.reviewDecision IS NULL
              AND ra.assignedAt < :cutoff
              AND a.status = 'IN_REVIEW'
              AND c.status = 'TEAM_REVIEW'
              AND NOT EXISTS (
                  SELECT successor.id
                  FROM ReviewAssignmentJpaEntity successor
                  WHERE successor.previousAssignmentId = ra.id
              )
            """)
    List<Object[]> findExpiredAssignmentRows(@Param("cutoff") Instant cutoff);
}
