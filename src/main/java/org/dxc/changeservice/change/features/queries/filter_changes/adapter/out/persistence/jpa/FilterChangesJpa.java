package org.dxc.changeservice.change.features.queries.filter_changes.adapter.out.persistence.jpa;

import com.querydsl.core.types.Predicate;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.ChangeJpaEntity;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.predicates.ChangePredicateBuilder;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.repositories.IChangeJpaRepository;
import org.dxc.changeservice.change.features.queries.filter_changes.application.ChangeFilter;
import org.dxc.changeservice.change.features.queries.filter_changes.application.port.out.IFilterChanges;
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
 * Outbound adapter supporting the filter changes jpa feature.
 *
 * @author SAADEN Yassin
 */

@Repository
public class FilterChangesJpa implements IFilterChanges {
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
     * Initializes FilterChangesJpa with its required collaborators.
     *
     * @param jpaRepository jpa repository
     */

    public FilterChangesJpa(IChangeJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }
    /**
     * Applies the supplied filter to the read model.
     *
     * @param filter filter criteria
     * @param req req
     * @return result
     */

    @Override
    @Transactional(readOnly = true)
    public PageResult<ChangeSummaryProjection> filter(ChangeFilter filter, PageQuery req) {
        Predicate predicate = ChangePredicateBuilder.from(filter);
        Pageable pageable = PageRequest.of(
                req.pageNumber(),
                req.pageSize(),
                JpaSortMapper.toSpringSort(req, CHANGE_SORT_FIELDS, DEFAULT_CHANGE_SORT)
        );

        Page<ChangeJpaEntity> entityPage = (predicate != null)
                ? jpaRepository.findAll(predicate, pageable)
                : jpaRepository.findAll(pageable);

        return JpaPaginationHelper.executeTwoPhaseQuery(
                entityPage,
                ChangeJpaEntity::getId,
                jpaRepository::findSummariesByIds,
                ChangeSummaryProjection::getId,
                req);
    }
}
