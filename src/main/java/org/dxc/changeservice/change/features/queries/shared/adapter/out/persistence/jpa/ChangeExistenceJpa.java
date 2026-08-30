package org.dxc.changeservice.change.features.queries.shared.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.adapter.out.persistence.jpa.repositories.IChangeJpaRepository;
import org.dxc.changeservice.change.features.queries.shared.application.ports.out.IChangeExistenceQuery;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * JPA read adapter for the Change existence query.
 */
@Repository
public class ChangeExistenceJpa implements IChangeExistenceQuery {

    private final IChangeJpaRepository changeJpaRepository;

    public ChangeExistenceJpa(IChangeJpaRepository changeJpaRepository) {
        this.changeJpaRepository = changeJpaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(UUID changeId) {
        return changeJpaRepository.existsById(changeId);
    }
}
