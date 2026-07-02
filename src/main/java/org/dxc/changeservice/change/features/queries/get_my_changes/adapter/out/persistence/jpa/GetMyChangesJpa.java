package org.dxc.changeservice.change.features.queries.get_my_changes.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.ChangeJpaEntity;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.repositories.IChangeJpaRepository;
import org.dxc.changeservice.change.features.queries.get_my_changes.application.port.out.IGetMyChanges;
import org.dxc.changeservice.change.features.queries.common.projections.ChangeSummaryProjection;
import org.dxc.changeservice.seedwork.adapter.out.persistence.jpa.utils.JpaPaginationHelper;
import org.dxc.changeservice.seedwork.adapter.out.persistence.jpa.utils.JpaSortMapper;
import org.dxc.changeservice.seedwork.query.pagination.PageQuery;
import org.dxc.changeservice.seedwork.query.pagination.PageResult;
import org.dxc.changeservice.seedwork.query.pagination.SortQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
/**
 * Outbound adapter supporting the get my changes jpa feature.
 *
 * @author SAADEN Yassin
 */

@Repository
public class GetMyChangesJpa implements IGetMyChanges {
    private static final Map<String, String> CHANGE_SORT_FIELDS = Map.of(
            "createdAt", "createdAt",
            "title", "title",
            "changeClientCampusId", "changeClientCampusId",
            "status", "status",
            "riskLevel", "riskLevel",
            "riskScore", "riskScore"
    );

    private static final SortQuery DEFAULT_CHANGE_SORT = SortQuery.desc("createdAt");

    private final IChangeJpaRepository jpaRepository;
    /**
     * Initializes GetMyChangesJpa with its required collaborators.
     *
     * @param jpaRepository jpa repository
     */

    public GetMyChangesJpa(IChangeJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }
    /**
     * Finds changes owned by the given Change Lead.
     *
     * @param changeLeadId Change Lead identifier
     * @param req req
     * @return result
     */

    @Override
    @Transactional(readOnly = true)
    public PageResult<ChangeSummaryProjection> findByChangeLeadId(String changeLeadId, PageQuery req) {
        Pageable pageable = PageRequest.of(
                req.pageNumber(),
                req.pageSize(),
                JpaSortMapper.toSpringSort(req, CHANGE_SORT_FIELDS, DEFAULT_CHANGE_SORT)
        );

        Page<ChangeJpaEntity> entityPage =
                jpaRepository.findByChangeLeadId(changeLeadId, pageable);

        return JpaPaginationHelper.executeTwoPhaseQuery(
                entityPage,
                ChangeJpaEntity::getId,
                jpaRepository::findSummariesByIds,
                ChangeSummaryProjection::getId,
                req);
    }
}
