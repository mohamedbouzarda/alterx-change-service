package org.dxc.changeservice.change.features.queries.get_action_by_id.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.adapter.out.persistence.jpa.repositories.IActionJpaRepository;
import org.dxc.changeservice.change.features.queries.get_action_by_id.application.port.out.IActionDetailQuery;
import org.dxc.changeservice.change.features.queries.get_action_by_id.application.projections.ActionDetailProjection;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * JPA adapter for bounded Action detail reads.
 */
@Repository
public class ActionDetailJpa implements IActionDetailQuery {

    private final IActionJpaRepository actionJpaRepository;

    public ActionDetailJpa(IActionJpaRepository actionJpaRepository) {
        this.actionJpaRepository = actionJpaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ActionDetailProjection> findByIdAndChangeId(UUID changeId, UUID actionId) {
        return actionJpaRepository.findDetailByIdAndChangeId(changeId, actionId);
    }
}
