package org.dxc.changeservice.change.features.queries.get_change_workflow_readiness.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.adapter.out.persistence.jpa.repositories.IChangeJpaRepository;
import org.dxc.changeservice.change.features.queries.get_change_workflow_readiness.application.port.out.IChangeWorkflowReadinessQuery;
import org.dxc.changeservice.change.features.queries.get_change_workflow_readiness.application.projections.ChangeWorkflowReadinessProjection;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * JPA adapter for Change workflow readiness projection queries.
 */
@Repository
public class ChangeWorkflowReadinessJpa implements IChangeWorkflowReadinessQuery {

    private final IChangeJpaRepository changeJpaRepository;

    public ChangeWorkflowReadinessJpa(IChangeJpaRepository changeJpaRepository) {
        this.changeJpaRepository = changeJpaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ChangeWorkflowReadinessProjection> findByChangeId(UUID changeId) {
        return changeJpaRepository.findWorkflowReadinessById(changeId);
    }
}
