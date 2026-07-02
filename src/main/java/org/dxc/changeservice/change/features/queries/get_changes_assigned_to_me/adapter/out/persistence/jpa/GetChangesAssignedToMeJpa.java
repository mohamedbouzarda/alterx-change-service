package org.dxc.changeservice.change.features.queries.get_changes_assigned_to_me.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.ChangeJpaEntity;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.repositories.IChangeJpaRepository;
import org.dxc.changeservice.change.features.queries.get_changes_assigned_to_me.application.port.out.IGetChangesAssignedToMe;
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
 * Outbound adapter supporting the get changes assigned to me jpa feature.
 *
 * @author SAADEN Yassin
 */

@Repository
public class GetChangesAssignedToMeJpa implements IGetChangesAssignedToMe {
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
     * Initializes GetChangesAssignedToMeJpa with its required collaborators.
     *
     * @param jpaRepository jpa repository
     */

    public GetChangesAssignedToMeJpa(IChangeJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }
    /**
     * Finds changes assigned to the given Team Lead.
     *
     * @param teamLeadId Team Lead identifier
     * @param req req
     * @return result
     */

    @Override
    @Transactional(readOnly = true)
    public PageResult<ChangeSummaryProjection> findByAssignedTeamLeadId(String teamLeadId, PageQuery req) {
        Pageable pageable = PageRequest.of(
                req.pageNumber(),
                req.pageSize(),
                JpaSortMapper.toSpringSort(req, CHANGE_SORT_FIELDS, DEFAULT_CHANGE_SORT)
        );

        Page<ChangeJpaEntity> entityPage =
                jpaRepository.findByAssignedTeamLeadId(teamLeadId, pageable);

        return JpaPaginationHelper.executeTwoPhaseQuery(
                entityPage,
                ChangeJpaEntity::getId,
                jpaRepository::findSummariesByIds,
                ChangeSummaryProjection::getId,
                req);
    }
}
