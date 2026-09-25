package org.dxc.changeservice.change.features.queries.filter_actions.adapter.out.persistence.jpa;

import com.querydsl.core.types.Predicate;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.ActionJpaEntity;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.predicates.ActionPredicateBuilder;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.repositories.IActionJpaRepository;
import org.dxc.changeservice.change.features.queries.filter_actions.application.ActionFilter;
import org.dxc.changeservice.change.features.queries.filter_actions.application.port.out.IFilterActions;
import org.dxc.changeservice.change.features.queries.filter_actions.application.projections.ActionSummaryProjection;
import org.dxc.changeservice.shared.adapter.out.persistence.jpa.utils.JpaPaginationHelper;
import org.dxc.changeservice.shared.adapter.out.persistence.jpa.utils.JpaSortMapper;
import org.dxc.changeservice.shared.pagination.PageQuery;
import org.dxc.changeservice.shared.pagination.PageResult;
import org.dxc.changeservice.shared.pagination.SortQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;
/**
 * Outbound adapter supporting the filter actions jpa feature.
 *
 */
@Repository
public class FilterActionsJpa implements IFilterActions {

    private static final Map<String, String> ACTION_SORT_FIELDS = Map.of(
            "createdAt", "createdAt",
            "title", "title",
            "status", "status",
            "key", "actionKey",
            "actionKey", "actionKey"
    );

    private static final SortQuery DEFAULT_ACTION_SORT = SortQuery.desc("createdAt");

    private final IActionJpaRepository jpaRepository;

    public FilterActionsJpa(IActionJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }
    /**
     * Applies the supplied filter to the read model.
     *
     * @param filter filter criteria
     * @param req request filter criteria
     * @return new command instance
     */
    @Override
    @Transactional(readOnly = true)
    public PageResult<ActionSummaryProjection> filter(
            UUID changeId,
            ActionFilter filter,
            PageQuery req
    ) {
        Predicate predicate = ActionPredicateBuilder.from(changeId, filter);
        Pageable pageable = PageRequest.of(
                req.pageNumber(), req.pageSize(),
                JpaSortMapper.toSpringSort(req, ACTION_SORT_FIELDS, DEFAULT_ACTION_SORT));

        Page<ActionJpaEntity> entityPage = (predicate != null)
                ? jpaRepository.findAll(predicate, pageable)
                : jpaRepository.findAll(pageable);

        return JpaPaginationHelper.executeTwoPhaseQuery(
                entityPage,
                ActionJpaEntity::getId,
                jpaRepository::findSummariesByIds,
                ActionSummaryProjection::getId,
                req);
    }
}
