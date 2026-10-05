package org.dxc.changeservice.change.features.queries.filter_pending_team_lead_decisions.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.adapter.out.persistence.jpa.repositories.IReviewAssignmentJpaRepository;
import org.dxc.changeservice.change.features.queries.filter_pending_team_lead_decisions.application.port.out.IFilterPendingTeamLeadDecisions;
import org.dxc.changeservice.change.features.queries.filter_pending_team_lead_decisions.application.projections.PendingTeamLeadDecisionProjection;
import org.dxc.changeservice.shared.pagination.PageQuery;
import org.dxc.changeservice.shared.pagination.PageResult;
import org.dxc.changeservice.shared.pagination.SortQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Outbound adapter reading pending Team Lead decisions through {@link IReviewAssignmentJpaRepository}.
 */
@Repository
public class FilterPendingTeamLeadDecisionsJpa implements IFilterPendingTeamLeadDecisions {
    private final IReviewAssignmentJpaRepository jpaRepository;

    public FilterPendingTeamLeadDecisionsJpa(IReviewAssignmentJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<PendingTeamLeadDecisionProjection> findPending(String teamLeadId, PageQuery pageRequest) {
        Page<PendingTeamLeadDecisionProjection> page = jpaRepository.findPendingDecisions(
                teamLeadId, PageRequest.of(pageRequest.pageNumber(), pageRequest.pageSize()));
        return new PageResult<>(
                page.getContent(),
                pageRequest.pageNumber(),
                pageRequest.pageSize(),
                page.getTotalElements(),
                List.of(SortQuery.asc("assignedAt")));
    }
}
