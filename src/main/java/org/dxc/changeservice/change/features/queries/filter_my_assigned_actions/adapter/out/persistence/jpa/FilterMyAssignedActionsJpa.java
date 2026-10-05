package org.dxc.changeservice.change.features.queries.filter_my_assigned_actions.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.adapter.out.persistence.jpa.repositories.IReviewAssignmentJpaRepository;
import org.dxc.changeservice.change.features.queries.filter_my_assigned_actions.application.port.out.IFilterMyAssignedActions;
import org.dxc.changeservice.change.features.queries.filter_my_assigned_actions.application.projections.MyAssignedActionProjection;
import org.dxc.changeservice.shared.pagination.PageQuery;
import org.dxc.changeservice.shared.pagination.PageResult;
import org.dxc.changeservice.shared.pagination.SortQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Outbound adapter reading the calling Team Lead assigned Actions through {@link IReviewAssignmentJpaRepository}.
 */
@Repository
public class FilterMyAssignedActionsJpa implements IFilterMyAssignedActions {
    private final IReviewAssignmentJpaRepository jpaRepository;

    public FilterMyAssignedActionsJpa(IReviewAssignmentJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<MyAssignedActionProjection> findAssigned(String teamLeadId, PageQuery pageRequest) {
        Page<MyAssignedActionProjection> page = jpaRepository.findAssignedActions(
                teamLeadId, PageRequest.of(pageRequest.pageNumber(), pageRequest.pageSize()));
        return new PageResult<>(
                page.getContent(),
                pageRequest.pageNumber(),
                pageRequest.pageSize(),
                page.getTotalElements(),
                List.of(SortQuery.asc("actionStatus"), SortQuery.asc("assignedAt")));
    }
}
