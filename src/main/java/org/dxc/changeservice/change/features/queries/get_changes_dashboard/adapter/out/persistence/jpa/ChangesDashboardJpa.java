package org.dxc.changeservice.change.features.queries.get_changes_dashboard.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.adapter.out.persistence.jpa.repositories.IActionJpaRepository;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.repositories.IChangeJpaRepository;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.repositories.IReviewAssignmentJpaRepository;
import org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.port.out.IChangesDashboardQuery;
import org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.projections.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * JPA adapter for executing database-aggregated dashboard queries.
 */
@Repository
public class ChangesDashboardJpa implements IChangesDashboardQuery {

    private final IChangeJpaRepository changeJpaRepository;
    private final IActionJpaRepository actionJpaRepository;
    private final IReviewAssignmentJpaRepository reviewAssignmentJpaRepository;

    public ChangesDashboardJpa(
            IChangeJpaRepository changeJpaRepository,
            IActionJpaRepository actionJpaRepository,
            IReviewAssignmentJpaRepository reviewAssignmentJpaRepository
    ) {
        this.changeJpaRepository = changeJpaRepository;
        this.actionJpaRepository = actionJpaRepository;
        this.reviewAssignmentJpaRepository = reviewAssignmentJpaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChangeStatusRiskCountProjection> countChangesByStatusAndRisk(String changeLeadId) {
        return changeJpaRepository.countChangesByStatusAndRisk(changeLeadId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActionStatusCountProjection> countActionsByStatus(String changeLeadId) {
        return actionJpaRepository.countActionsByStatus(changeLeadId);
    }

    @Override
    @Transactional(readOnly = true)
    public PendingAssignmentsProjection countPendingAssignments(String changeLeadId) {
        PendingAssignmentsProjection projection = reviewAssignmentJpaRepository.countPendingAssignments(changeLeadId);
        return projection != null ? projection : new DefaultPendingAssignmentsProjection(0, 0);
    }

    @Override
    @Transactional(readOnly = true)
    public long countChangesReadyForExecution(String changeLeadId) {
        return changeJpaRepository.countChangesReadyForExecution(changeLeadId);
    }

    @Override
    @Transactional(readOnly = true)
    public long countChangesReadyToComplete(String changeLeadId) {
        return changeJpaRepository.countChangesReadyToComplete(changeLeadId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DashboardRecentChangeProjection> findRecentChanges(String changeLeadId, int limit) {
        return changeJpaRepository.findRecentChanges(changeLeadId, PageRequest.of(0, limit));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Instant> findCreationInstantsSince(String changeLeadId, Instant since) {
        return changeJpaRepository.findCreationInstantsSince(changeLeadId, since);
    }

    private record DefaultPendingAssignmentsProjection(
            long changesWithPending,
            long pendingAssignments
    ) implements PendingAssignmentsProjection {
        @Override
        public long getChangesWithPending() {
            return changesWithPending;
        }

        @Override
        public long getPendingAssignments() {
            return pendingAssignments;
        }
    }
}
