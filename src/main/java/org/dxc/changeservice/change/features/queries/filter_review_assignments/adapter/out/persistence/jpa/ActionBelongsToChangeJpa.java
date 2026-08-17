package org.dxc.changeservice.change.features.queries.filter_review_assignments.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.adapter.out.persistence.jpa.repositories.IActionJpaRepository;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.port.out.IActionBelongsToChangeQuery;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * JPA adapter that verifies nested Action routes cannot cross Change boundaries.
 */
@Repository
public class ActionBelongsToChangeJpa implements IActionBelongsToChangeQuery {

    private final IActionJpaRepository actionJpaRepository;

    public ActionBelongsToChangeJpa(IActionJpaRepository actionJpaRepository) {
        this.actionJpaRepository = actionJpaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByIdAndChangeId(UUID actionId, UUID changeId) {
        return actionJpaRepository.existsByIdAndChangeId(actionId, changeId);
    }
}
