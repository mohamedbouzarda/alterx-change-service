package org.dxc.changeservice.change.adapter.out.persistence.jpa.repositories;

import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.ChangeJpaEntity;
import org.dxc.changeservice.change.features.queries.shared.application.projections.ChangeSummaryProjection;
import org.dxc.changeservice.change.features.queries.shared.application.projections.ChangeDetailProjection;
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

public interface IChangeJpaRepository extends JpaRepository<ChangeJpaEntity, UUID>, QuerydslPredicateExecutor<ChangeJpaEntity> {
    /**
     * WHY @EntityGraph here: findByIdWithFullGraph is used by every command handler
     * (findById → mutate → save). Without it, accessing actions/attachments after load
     * triggers separate queries. The EntityGraph ensures one JOIN query loads everything.
     */
    @EntityGraph(attributePaths = {"actions", "actions.reviewAssignments", "attachments"})
    @Query("SELECT c FROM ChangeJpaEntity c WHERE c.id = :id")
    Optional<ChangeJpaEntity> findByIdWithFullGraph(@Param("id") UUID id);

    @EntityGraph(attributePaths = {"actions", "actions.reviewAssignments", "attachments"})
    @Query("SELECT c FROM ChangeJpaEntity c WHERE c.changeKey = :changeKey")
    Optional<ChangeJpaEntity> findByChangeKeyWithFullGraph(@Param("changeKey") String changeKey);

    /**
     * WHY @EntityGraph here: findByKey is used by the detail query handler.
     * Without it, the returned entity has lazy collections that trigger N+1 on access.
     */
    @Query(value = "SELECT * FROM changes WHERE id = :id AND is_deleted = true", nativeQuery = true)
    Optional<ChangeJpaEntity> findRestorableById(@Param("id") UUID id);

    boolean existsByChangeKey(String changeKey);

    /**
     * Returns core Change detail and child collection counts without loading
     * actions, assignments, or attachments.
     */
    @Query("""
            SELECT
                c.id                    AS id,
                c.changeKey             AS changeKey,
                c.title                 AS title,
                c.description           AS description,
                c.clientCampusId      AS clientCampusId,
                c.ownerCampusId   AS ownerCampusId,
                c.status                AS status,
                c.probability           AS probability,
                c.impactLevel           AS impactLevel,
                c.riskScore             AS riskScore,
                c.riskLevel             AS riskLevel,
                c.changeLeadId          AS changeLeadId,
                c.createdAt             AS createdAt,
                (SELECT COUNT(a) FROM ActionJpaEntity a WHERE a.change = c) AS actionCount,
                (SELECT COUNT(att) FROM AttachmentJpaEntity att WHERE att.change = c) AS attachmentCount
            FROM ChangeJpaEntity c
            WHERE c.id = :id
            """)
    Optional<ChangeDetailProjection> findDetailById(@Param("id") UUID id);

    @Query("""
            SELECT
                c.id                    AS id,
                c.changeKey             AS changeKey,
                c.title                 AS title,
                c.description           AS description,
                c.clientCampusId      AS clientCampusId,
                c.ownerCampusId   AS ownerCampusId,
                c.status                AS status,
                c.probability           AS probability,
                c.impactLevel           AS impactLevel,
                c.riskScore             AS riskScore,
                c.riskLevel             AS riskLevel,
                c.changeLeadId          AS changeLeadId,
                c.createdAt             AS createdAt,
                (SELECT COUNT(a) FROM ActionJpaEntity a WHERE a.change = c) AS actionCount,
                (SELECT COUNT(att) FROM AttachmentJpaEntity att WHERE att.change = c) AS attachmentCount
            FROM ChangeJpaEntity c
            WHERE c.changeKey = :changeKey
            """)
    Optional<ChangeDetailProjection> findDetailByChangeKey(@Param("changeKey") String changeKey);

    /**
     * Returns a stable page of active Change identifiers for a client campus.
     * The entity-level SQL restriction excludes soft-deleted Changes.
     *
     * @param campusId client campus identifier
     * @param pageable requested page
     * @return page of Change identifiers
     */
    @Query("""
            SELECT c.id
            FROM ChangeJpaEntity c
            WHERE c.clientCampusId = :campusId
            """)
    Page<UUID> findActiveIdsByClientCampusId(
            @Param("campusId") String campusId,
            Pageable pageable);

    /**
     * Returns a stable page of active Change identifiers for an owner campus.
     * The entity-level SQL restriction excludes soft-deleted Changes.
     *
     * @param campusId owner campus identifier
     * @param pageable requested page
     * @return page of Change identifiers
     */
    @Query("""
            SELECT c.id
            FROM ChangeJpaEntity c
            WHERE c.ownerCampusId = :campusId
            """)
    Page<UUID> findActiveIdsByOwnerCampusId(
            @Param("campusId") String campusId,
            Pageable pageable);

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
                c.clientCampusId AS clientCampusId,
                c.ownerCampusId AS ownerCampusId,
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
